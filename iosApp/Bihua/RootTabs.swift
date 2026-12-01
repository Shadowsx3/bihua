import SwiftUI
import UIKit
import UniformTypeIdentifiers
import BihuaKit

/// Native chrome colours for the tab bar, navigation bars, and their bar-button
/// items. The tint is dynamic so an initial dark launch already gets light
/// glyphs before the shared theme reports back through `applyTheme`.
private enum BihuaChrome {
    static let ink = UIColor(red: 0.12, green: 0.17, blue: 0.14, alpha: 1)
    static let darkInk = UIColor(red: 0.96, green: 0.95, blue: 0.90, alpha: 1)
    static let paper = UIColor(red: 0.984, green: 0.976, blue: 0.937, alpha: 1)
    static let night = UIColor(red: 0.078, green: 0.106, blue: 0.165, alpha: 1)

    static let tint = UIColor { traits in
        traits.userInterfaceStyle == .dark ? darkInk : ink
    }

    static let background = UIColor { traits in
        traits.userInterfaceStyle == .dark ? night : paper
    }

    static let unselectedTint = UIColor { traits in
        traits.userInterfaceStyle == .dark
            ? UIColor(red: 0.72, green: 0.78, blue: 0.74, alpha: 1)
            : UIColor(red: 0.30, green: 0.37, blue: 0.32, alpha: 1)
    }

    /// A real tab-bar appearance, not just the two tint properties. On iPadOS
    /// 26/27 the top tab bar draws its selected label through the inline item
    /// appearance; leaving that to the system puts a mint label on a mint pill
    /// in light mode and washes out dark mode. The opaque paper/night
    /// background keeps the selected ink and muted unselected tone readable in
    /// both themes, for the stacked (iPhone), inline, and compact inline
    /// (iPad) layouts.
    static func tabBarAppearance() -> UITabBarAppearance {
        let appearance = UITabBarAppearance()
        appearance.configureWithOpaqueBackground()
        appearance.backgroundColor = UIColor { traits in
            traits.userInterfaceStyle == .dark ? night : paper
        }
        let item = UITabBarItemAppearance()
        item.normal.iconColor = unselectedTint
        item.normal.titleTextAttributes = [.foregroundColor: unselectedTint]
        item.selected.iconColor = tint
        item.selected.titleTextAttributes = [.foregroundColor: tint]
        appearance.stackedLayoutAppearance = item
        appearance.inlineLayoutAppearance = item
        appearance.compactInlineLayoutAppearance = item
        return appearance
    }
}

private let bihuaRoutes = ["home", "characters", "practice", "progress", "settings"]

/// The small surface `RootTabsView` needs from a shell. iPhone uses a real
/// UITabBarController; iPad uses the sidebar layout below because the native
/// iOS 26 sidebar presents as an overlay sheet over a full-bleed Compose view.
protocol BihuaShell: UIViewController {
    var selectedNavigation: UINavigationController? { get }
    func select(route: String)
    func popCurrent()
    func setImmersiveHidden(_ hidden: Bool)
    func setOnboardingHidden(_ hidden: Bool)
    func reassertChrome()
    func applyOrientation()
    func applyTheme(dark: Bool)
    func applyTabTint(force: Bool)
}

/// The native iPhone/iPad shell. iPhone keeps the system tab bar; iPad keeps
/// the same five navigation stacks in a native left sidebar so every
/// destination, including Settings, is visible at the 810pt iPad width.
struct RootTabsView: UIViewControllerRepresentable {
    /// Keeps the Compose layer in step with the system Reduce Motion switch,
    /// including changes made while the app is in the foreground.
    final class Coordinator {
        private var observer: NSObjectProtocol?
        private var activationObserver: NSObjectProtocol?

        init() {
            apply()
            observer = NotificationCenter.default.addObserver(
                forName: UIAccessibility.reduceMotionStatusDidChangeNotification,
                object: nil,
                queue: .main
            ) { [weak self] _ in
                self?.apply()
            }
            // Returning from the system Settings app must pick up a newly
            // granted notification permission.
            activationObserver = NotificationCenter.default.addObserver(
                forName: UIApplication.didBecomeActiveNotification,
                object: nil,
                queue: .main
            ) { _ in
                MainViewControllerKt.refreshReminders()
            }
        }

        deinit {
            if let observer {
                NotificationCenter.default.removeObserver(observer)
            }
            if let activationObserver {
                NotificationCenter.default.removeObserver(activationObserver)
            }
        }

        private func apply() {
            IosAccessibility.shared.setSystemReduceMotion(enabled: UIAccessibility.isReduceMotionEnabled)
        }
    }

    func makeCoordinator() -> Coordinator { Coordinator() }

    func makeUIViewController(context: Context) -> UIViewController {
        let shell: BihuaShell
        if UIDevice.current.userInterfaceIdiom == .pad {
            shell = BihuaPadShellController()
        } else {
            let tabController = BihuaTabBarController()
            tabController.delegate = tabController
            shell = tabController
        }
        let pickerHost = DocumentPickerHost()
        let titles = ["Home", "Characters", "Practice", "Progress", "Settings"]
        let icons = [
            "house.fill",
            "square.grid.2x2.fill",
            "paintbrush.pointed.fill",
            "chart.bar.xaxis",
            "gearshape.fill",
        ]
        let routes = bihuaRoutes
        let select: (String) -> Void = { [weak shell] route in
            shell?.select(route: route)
        }
        let presentTour: () -> Void = { [weak shell] in
            guard let shell, shell.presentedViewController == nil else { return }
            let tour = MainViewControllerKt.TourOverlayViewController(
                onSelectTab: select,
                onClose: { [weak shell] in
                    shell?.dismiss(animated: false)
                }
            )
            tour.modalPresentationStyle = .overFullScreen
            tour.view.backgroundColor = .clear
            tour.view.isOpaque = false
            shell.present(tour, animated: false)
        }
        let pop: () -> Void = { [weak shell] in
            shell?.popCurrent()
        }
        let shareFile: (String) -> Void = { [weak shell] path in
            guard
                let shell,
                let navigation = shell.selectedNavigation
            else { return }
            let activity = UIActivityViewController(
                activityItems: [URL(fileURLWithPath: path)],
                applicationActivities: nil
            )
            if let popover = activity.popoverPresentationController {
                popover.sourceView = navigation.view
                popover.sourceRect = CGRect(
                    x: navigation.view.bounds.midX,
                    y: navigation.view.bounds.midY,
                    width: 1,
                    height: 1
                )
                popover.permittedArrowDirections = []
            }
            // Kotlin records the backup only when the share completes; a
            // cancelled sheet must not look like a saved copy.
            activity.completionWithItemsHandler = { _, completed, _, _ in
                if completed {
                    MainViewControllerKt.backupShared(path: path)
                }
            }
            navigation.present(activity, animated: true)
        }
        let saveFile: (String) -> Void = { [weak shell] path in
            guard
                let shell,
                let navigation = shell.selectedNavigation
            else { return }
            let picker = UIDocumentPickerViewController(
                forExporting: [URL(fileURLWithPath: path)],
                asCopy: true
            )
            navigation.present(picker, animated: true)
        }
        let shareText: (String, String) -> Void = { [weak shell] subject, body in
            guard
                let shell,
                let navigation = shell.selectedNavigation
            else { return }
            let activity = UIActivityViewController(
                activityItems: [body],
                applicationActivities: nil
            )
            // Mail reads the subject from this key; other apps ignore it and
            // send the visible body, which already starts with "Bihua report".
            activity.setValue(subject, forKey: "subject")
            if let popover = activity.popoverPresentationController {
                popover.sourceView = navigation.view
                popover.sourceRect = CGRect(
                    x: navigation.view.bounds.midX,
                    y: navigation.view.bounds.midY,
                    width: 1,
                    height: 1
                )
                popover.permittedArrowDirections = []
            }
            navigation.present(activity, animated: true)
        }
        let speechUnavailable: (String) -> Void = { [weak shell] message in
            guard let shell else { return }
            let alert = UIAlertController(
                title: "Voice unavailable",
                message: message,
                preferredStyle: .alert
            )
            alert.addAction(UIAlertAction(title: "OK", style: .default))
            shell.present(alert, animated: true)
        }
        let renderProgressPdf: (String) -> Void = { [weak shell] path in
            guard let shell else { return }
            if let pdf = ProgressPdfRenderer.make(from: path) {
                shareFile(pdf)
            } else {
                let alert = UIAlertController(
                    title: "Could not create the PDF",
                    message: "The report data was not readable.",
                    preferredStyle: .alert
                )
                alert.addAction(UIAlertAction(title: "OK", style: .default))
                shell.present(alert, animated: true)
            }
        }
        let renderWorksheetPdf: (String) -> Void = { [weak shell] path in
            guard let shell else { return }
            if let result = WorksheetPdfRenderer.make(from: path) {
                if result.action == "save" {
                    saveFile(result.path)
                } else {
                    shareFile(result.path)
                }
            } else {
                let alert = UIAlertController(
                    title: "Could not create the worksheet",
                    message: "The sheet data was not readable.",
                    preferredStyle: .alert
                )
                alert.addAction(UIAlertAction(title: "OK", style: .default))
                shell.present(alert, animated: true)
            }
        }
        #if !targetEnvironment(simulator)
        InkRecognitionService.shared.activate()
        #endif
        let inkCheck: (String) -> Void = { path in
            #if !targetEnvironment(simulator)
            InkRecognitionService.shared.handle(path: path)
            #endif
        }
        let inkModel: (String) -> Void = { tag in
            #if !targetEnvironment(simulator)
            InkRecognitionService.shared.prepareModel(tag: tag)
            #endif
        }
        let onboardingChanged: (KotlinBoolean) -> Void = { [weak shell] visible in
            shell?.setOnboardingHidden(visible.boolValue)
        }
        let requestFilePicker: () -> Void = { [weak shell] in
            guard
                let shell,
                let navigation = shell.selectedNavigation
            else { return }
            let picker = UIDocumentPickerViewController(
                // The other platform exports a .zip containing backup.json + progress.db.
                forOpeningContentTypes: [
                    .json, .zip, .plainText, .commaSeparatedText, .tabSeparatedText,
                ],
                asCopy: true
            )
            let delegate = DocumentPickerDelegate()
            pickerHost.delegate = delegate
            picker.delegate = delegate
            navigation.present(picker, animated: true)
        }
        let applyTheme: (KotlinBoolean) -> Void = { [weak shell] dark in
            shell?.applyTheme(dark: dark.boolValue)
        }
        let orientationSetting: (String) -> Void = { [weak shell] value in
            OrientationPolicy.shared.setting = value
            shell?.applyOrientation()
        }
        var push: ((String) -> Void)!
        push = { [weak shell] route in
            guard
                let shell,
                let navigation = shell.selectedNavigation
            else { return }
            let screen = MainViewControllerKt.MainViewController(
                route: route,
                onSelectTab: select,
                onPush: push,
                onThemeChange: applyTheme,
                onPop: pop,
                onShareFile: shareFile,
                onShareText: shareText,
                onRequestFilePicker: requestFilePicker,
                onOnboardingChanged: onboardingChanged,
                onRenderProgressPdf: renderProgressPdf,
                onRenderWorksheetPdf: renderWorksheetPdf,
                onRequestInkCheck: inkCheck,
                onRequestInkModel: inkModel,
                onShowTour: presentTour,
                onOrientationSetting: orientationSetting,
                onSpeechUnavailable: speechUnavailable
            )
            screen.navigationItem.title = Self.title(for: route)
            screen.navigationItem.largeTitleDisplayMode = .never
            let immersive = route == "quest" || route == "review"
            shell.setImmersiveHidden(immersive)
            (navigation as? RootNavigationController)?.immersiveController = immersive ? screen : nil
            if route == "quest" {
                let night = BihuaChrome.night
                screen.overrideUserInterfaceStyle = .dark
                screen.view.backgroundColor = night
                navigation.view.backgroundColor = night
                shell.view.backgroundColor = night
            }
            (navigation as? RootNavigationController)?.register(screen, route: route)
            navigation.pushViewController(screen, animated: true)
            if let coordinator = navigation.transitionCoordinator {
                coordinator.animate(alongsideTransition: nil) { _ in
                    shell.reassertChrome()
                }
            } else {
                shell.reassertChrome()
            }
            shell.applyOrientation()
        }
        let controllers = [
            tab(title: titles[0], icon: icons[0], route: routes[0], hidesBar: true, onSelect: select, onPush: push, onThemeChange: applyTheme, onShareFile: shareFile, onShareText: shareText, onRequestFilePicker: requestFilePicker, onOnboardingChanged: onboardingChanged, onRenderProgressPdf: renderProgressPdf, onRenderWorksheetPdf: renderWorksheetPdf, onRequestInkCheck: inkCheck, onRequestInkModel: inkModel, onShowTour: presentTour, onOrientationSetting: orientationSetting, onSpeechUnavailable: speechUnavailable),
            tab(title: titles[1], icon: icons[1], route: routes[1], hidesBar: true, onSelect: select, onPush: push, onThemeChange: applyTheme, onShareFile: shareFile, onShareText: shareText, onRequestFilePicker: requestFilePicker, onOnboardingChanged: onboardingChanged, onRenderProgressPdf: renderProgressPdf, onRenderWorksheetPdf: renderWorksheetPdf, onRequestInkCheck: inkCheck, onRequestInkModel: inkModel, onShowTour: presentTour, onOrientationSetting: orientationSetting, onSpeechUnavailable: speechUnavailable),
            tab(title: titles[2], icon: icons[2], route: routes[2], hidesBar: true, onSelect: select, onPush: push, onThemeChange: applyTheme, onShareFile: shareFile, onShareText: shareText, onRequestFilePicker: requestFilePicker, onOnboardingChanged: onboardingChanged, onRenderProgressPdf: renderProgressPdf, onRenderWorksheetPdf: renderWorksheetPdf, onRequestInkCheck: inkCheck, onRequestInkModel: inkModel, onShowTour: presentTour, onOrientationSetting: orientationSetting, onSpeechUnavailable: speechUnavailable),
            tab(title: titles[3], icon: icons[3], route: routes[3], hidesBar: true, onSelect: select, onPush: push, onThemeChange: applyTheme, onShareFile: shareFile, onShareText: shareText, onRequestFilePicker: requestFilePicker, onOnboardingChanged: onboardingChanged, onRenderProgressPdf: renderProgressPdf, onRenderWorksheetPdf: renderWorksheetPdf, onRequestInkCheck: inkCheck, onRequestInkModel: inkModel, onShowTour: presentTour, onOrientationSetting: orientationSetting, onSpeechUnavailable: speechUnavailable),
            tab(title: titles[4], icon: icons[4], route: routes[4], hidesBar: true, onSelect: select, onPush: push, onThemeChange: applyTheme, onShareFile: shareFile, onShareText: shareText, onRequestFilePicker: requestFilePicker, onOnboardingChanged: onboardingChanged, onRenderProgressPdf: renderProgressPdf, onRenderWorksheetPdf: renderWorksheetPdf, onRequestInkCheck: inkCheck, onRequestInkModel: inkModel, onShowTour: presentTour, onOrientationSetting: orientationSetting, onSpeechUnavailable: speechUnavailable),
        ]

        if let tabController = shell as? BihuaTabBarController {
            tabController.viewControllers = controllers
            tabController.tabBar.tintColor = BihuaChrome.tint
            tabController.tabBar.unselectedItemTintColor = BihuaChrome.unselectedTint
            tabController.tabBar.standardAppearance = BihuaChrome.tabBarAppearance()
            tabController.tabBar.scrollEdgeAppearance = BihuaChrome.tabBarAppearance()
            // The iPadOS 26 top tab bar is not a UITabBar, so it ignores both
            // the item appearance and the tabBar tint. It reads the controller
            // view's tint; give it the same dynamic ink so the selected label
            // stays readable on the tinted pill in dark mode.
            tabController.view.tintColor = BihuaChrome.tint
            tabController.applyTabTint(force: true)
        } else if let padShell = shell as? BihuaPadShellController {
            padShell.setControllers(controllers, titles: titles, icons: icons)
        }

        for case let navigation as RootNavigationController in controllers {
            navigation.onTopControllerChanged = { [weak shell, weak navigation] top in
                guard let shell, let navigation else { return }
                shell.setImmersiveHidden(
                    top != nil && top === navigation.immersiveController
                )
            }
        }

        shell.view.tintColor = BihuaChrome.tint
        shell.view.backgroundColor = BihuaChrome.background
        #if DEBUG
        // Screenshot and QA helper: `-tab 2` opens that tab; `-push
        // character/SIMPLIFIED:爱` opens a detail route.
        let args = ProcessInfo.processInfo.arguments
        if let index = args.firstIndex(of: "-tab"), index + 1 < args.count,
           let selected = Int(args[index + 1]), selected < controllers.count {
            if let tabController = shell as? BihuaTabBarController {
                tabController.selectedIndex = selected
            } else if let padShell = shell as? BihuaPadShellController {
                padShell.select(index: selected)
            }
        }
        if let index = args.firstIndex(of: "-push"), index + 1 < args.count {
            let route = args[index + 1]
            DispatchQueue.main.async { push(route) }
        }
        #endif
        return shell
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}

    private func tab(
        title: String,
        icon: String,
        route: String,
        hidesBar: Bool,
        onSelect: @escaping (String) -> Void,
        onPush: @escaping (String) -> Void,
        onThemeChange: @escaping (KotlinBoolean) -> Void,
        onShareFile: @escaping (String) -> Void,
        onShareText: @escaping (String, String) -> Void,
        onRequestFilePicker: @escaping () -> Void,
        onOnboardingChanged: @escaping (KotlinBoolean) -> Void,
        onRenderProgressPdf: @escaping (String) -> Void,
        onRenderWorksheetPdf: @escaping (String) -> Void,
        onRequestInkCheck: @escaping (String) -> Void,
        onRequestInkModel: @escaping (String) -> Void,
        onShowTour: @escaping () -> Void,
        onOrientationSetting: @escaping (String) -> Void,
        onSpeechUnavailable: @escaping (String) -> Void
    ) -> UINavigationController {
        var screen: UIViewController!
        let navigation = RootNavigationController()
        navigation.hidesBarAtRoot = hidesBar
        screen = MainViewControllerKt.MainViewController(
            route: route,
            onSelectTab: onSelect,
            onPush: onPush,
            onThemeChange: onThemeChange,
            onPop: { [weak navigation] in
                navigation?.popViewController(animated: true)
            },
            onShareFile: onShareFile,
            onShareText: onShareText,
            onRequestFilePicker: onRequestFilePicker,
            onOnboardingChanged: onOnboardingChanged,
            onRenderProgressPdf: onRenderProgressPdf,
            onRenderWorksheetPdf: onRenderWorksheetPdf,
            onRequestInkCheck: onRequestInkCheck,
            onRequestInkModel: onRequestInkModel,
            onShowTour: onShowTour,
            onOrientationSetting: onOrientationSetting,
            onSpeechUnavailable: onSpeechUnavailable
        )
        navigation.register(screen, route: route)
        screen.navigationItem.title = title
        // Every tab root draws its own shared header. Pushed screens still get
        // the native bar and back button, so the detail keeps the standard
        // swipe/back affordance without a duplicate root title.
        screen.navigationItem.largeTitleDisplayMode = .never
        navigation.setViewControllers([screen], animated: false)
        navigation.navigationBar.prefersLargeTitles = false
        navigation.navigationBar.tintColor = BihuaChrome.tint
        navigation.setNavigationBarHidden(hidesBar, animated: false)
        navigation.tabBarItem = UITabBarItem(
            title: title,
            image: UIImage(systemName: icon),
            selectedImage: UIImage(systemName: icon)
        )
        return navigation
    }

    private static func title(for route: String) -> String {
        if route == "review" { return "Review" }
        if route == "quest" { return "Spell quest" }
        if route == "dictionary" { return "Dictionary" }
        if route == "report" { return "Send a report" }
        if route == "word-practice" { return "Word practice" }
        if route == "lists" { return "Study lists" }
        if route == "worksheet" { return "" }
        if route == "mnemonic" { return "Mnemonic palace" }
        if route == "drill-list" { return "List drill" }
        if route == "paper-list" { return "List paper" }
        if route.hasPrefix("list/") { return "Study list" }
        if route.hasPrefix("stroke/") { return "Stroke order" }
        if route.hasPrefix("compare/") { return "Compare" }
        // The Practice page draws its own title; a native one would duplicate it.
        if route.hasPrefix("practice/") { return "" }
        if route.hasPrefix("paper/") { return "Practice sheet" }
        if route.hasPrefix("drill/") { return "Character drill" }
        if route.hasPrefix("character/") {
            // One generic title for every detail page: the large glyph in the
            // card is the character, so a mini duplicate in the bar is noise.
            return "Details"
        }
        return route
    }
}

/// Owns tab-bar visibility for immersive flows. iPadOS 18+ draws a
/// floating/top tab bar, so `tabBar.isHidden` alone can leave it on screen;
/// use `UITabBarController.setTabBarHidden` and reapply after layout changes.
final class BihuaTabBarController: UITabBarController, UITabBarControllerDelegate, BihuaShell {
    private var onboardingHidden = false
    private var immersiveHidden = false
    private var lastAppliedHidden: Bool?
    private var lastReportedTabClearance: CGFloat = -1

    override var supportedInterfaceOrientations: UIInterfaceOrientationMask {
        (selectedViewController as? RootNavigationController)?.supportedInterfaceOrientations
            ?? .allButUpsideDown
    }

    override var shouldAutorotate: Bool { true }

    var selectedNavigation: UINavigationController? {
        selectedViewController as? UINavigationController
    }

    func select(route: String) {
        guard let index = bihuaRoutes.firstIndex(of: route) else { return }
        selectedIndex = index
        applyOrientation()
    }

    func popCurrent() {
        guard let navigation = selectedNavigation else { return }
        if let root = navigation as? RootNavigationController {
            guard root.popOnce() else { return }
        } else {
            navigation.popViewController(animated: true)
        }
        navigation.view.backgroundColor = BihuaChrome.background
        navigation.viewControllers.forEach { $0.view.isHidden = false }
        setImmersiveHidden(false)
        view.backgroundColor = BihuaChrome.background
        applyOrientation()
    }

    func applyTheme(dark: Bool) {
        let style: UIUserInterfaceStyle = dark ? .dark : .light
        let traits = UITraitCollection(userInterfaceStyle: style)
        let ink = BihuaChrome.tint.resolvedColor(with: traits)
        let soft = BihuaChrome.unselectedTint.resolvedColor(with: traits)
        let paper = BihuaChrome.background.resolvedColor(with: traits)
        let title = ink
        overrideUserInterfaceStyle = style
        view.backgroundColor = paper
        view.tintColor = ink
        tabBar.backgroundColor = paper
        tabBar.tintColor = ink
        tabBar.unselectedItemTintColor = soft
        tabBar.standardAppearance = BihuaChrome.tabBarAppearance()
        tabBar.scrollEdgeAppearance = BihuaChrome.tabBarAppearance()
        applyTabTint(force: true)
        viewControllers?.forEach { child in
            child.overrideUserInterfaceStyle = style
            guard let navigation = child as? UINavigationController else { return }
            Self.applyNavigationTheme(navigation, style: style, title: title)
        }
    }

    static func applyNavigationTheme(
        _ navigation: UINavigationController,
        style: UIUserInterfaceStyle,
        title: UIColor
    ) {
        let traits = UITraitCollection(userInterfaceStyle: style)
        let tint = BihuaChrome.tint.resolvedColor(with: traits)
        navigation.overrideUserInterfaceStyle = style
        navigation.navigationBar.overrideUserInterfaceStyle = style
        navigation.navigationBar.tintColor = tint
        let appearance = UINavigationBarAppearance()
        appearance.configureWithDefaultBackground()
        appearance.largeTitleTextAttributes = [.foregroundColor: title]
        appearance.titleTextAttributes = [.foregroundColor: title]
        navigation.navigationBar.standardAppearance = appearance
        navigation.navigationBar.scrollEdgeAppearance = appearance
        navigation.viewControllers.forEach { screen in
            screen.navigationItem.leftBarButtonItem?.tintColor = tint
            screen.navigationItem.rightBarButtonItem?.tintColor = tint
            screen.navigationItem.backBarButtonItem?.tintColor = tint
        }
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        // Grades are saved by a coalescing background writer. Flush the newest
        // document before the system suspends or kills the app, so a just-graded
        // card can never be lost.
        NotificationCenter.default.addObserver(
            self,
            selector: #selector(flushProgressWrites),
            name: UIApplication.willResignActiveNotification,
            object: nil
        )
        NotificationCenter.default.addObserver(
            self,
            selector: #selector(flushProgressWrites),
            name: UIApplication.willTerminateNotification,
            object: nil
        )
    }

    deinit {
        NotificationCenter.default.removeObserver(self)
    }

    @objc private func flushProgressWrites() {
        MainViewControllerKt.flushProgress()
    }

    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        // Rotation, split view, and Stage Manager resizes can recompute the tab
        // bar. Reassert the current intent without animating, so it cannot
        // flash and an iOS 26 floating pill cannot reappear on a hidden screen.
        applyChrome(animated: false, force: true)
        applyTabTint()
    }

    func setOnboardingHidden(_ hidden: Bool) {
        guard onboardingHidden != hidden else { return }
        onboardingHidden = hidden
        applyChrome(animated: false)
    }

    func setImmersiveHidden(_ hidden: Bool) {
        immersiveHidden = hidden
        // Reassert even when the intent is unchanged: a push or pop can reset
        // the platform flag while our own state stays the same.
        applyChrome(animated: false, force: true)
    }

    /// iPadOS 18+ draws the top tab bar in a separate floating tab-bar view
    /// that does not inherit `controller.tabBar.tintColor`; it keeps the app's
    /// AccentColor, which is the pale mint that washed out the selected label
    /// in light mode. Walk the public `UITabBar` instances in the controller
    /// hierarchy and give each the dynamic ink tint. The floating bar rejects
    /// the appearance setters, so only touch `tintColor` here. iPhone's
    /// bottom bar keeps its own appearance from `applyTheme`.
    func applyTabTint(force: Bool = false) {
        applyTabTint(in: view, force: force)
    }

    private func applyTabTint(in view: UIView, force: Bool) {
        if let bar = view as? UITabBar, force || bar.tintColor !== BihuaChrome.tint {
            bar.tintColor = BihuaChrome.tint
        }
        for child in view.subviews {
            applyTabTint(in: child, force: force)
        }
    }

    /// Reapply after a push or pop animation has settled; used by the shell and
    /// the navigation controller delegate.
    func reassertChrome() {
        applyChrome(animated: false, force: true)
    }

    private func applyChrome(animated: Bool, force: Bool = false) {
        let hidden = onboardingHidden || immersiveHidden
        let changed = lastAppliedHidden != hidden
        guard changed || force else { return }
        lastAppliedHidden = hidden
        if changed, #available(iOS 18.0, *) {
            setTabBarHidden(hidden, animated: animated)
        }
        // iOS 26's floating glass tab bar can survive the controller flag on a
        // real device. Hide the view itself as well, and restore every bit of
        // it on pop, rotation, and tab return. Only touch a property that is
        // actually wrong, so reasserting during layout cannot start a loop.
        if tabBar.isHidden != hidden {
            tabBar.isHidden = hidden
        }
        let alpha: CGFloat = hidden ? 0 : 1
        if tabBar.alpha != alpha {
            tabBar.alpha = alpha
        }
        if tabBar.isUserInteractionEnabled != !hidden {
            tabBar.isUserInteractionEnabled = !hidden
        }
        // iOS 26/27 wraps the floating bar in one or more glass containers.
        // Hiding the bar alone can leave the blurred platter fading over the
        // first second of an immersive screen. Hide every chrome ancestor of
        // the bar below the controller's own view; that view still hosts the
        // navigation content and is never touched.
        var chromeHost = tabBar.superview
        while let host = chromeHost, host !== view {
            if host.isHidden != hidden {
                host.isHidden = hidden
            }
            chromeHost = host.superview
        }
        applyContentClearance(hidden: hidden)
    }

    /// The iOS 26 floating tab bar sits over the content and does not always
    /// contribute its height to the child safe area. Reserve that height on the
    /// child navigation controllers so scroll views end above the pill. The
    /// background stays full-bleed; only the safe area grows. Immersive screens
    /// (quest, review) and a top iPad tab bar keep zero clearance.
    private func applyContentClearance(hidden: Bool) {
        guard !hidden, #available(iOS 26.0, *) else {
            setBottomClearance(0)
            return
        }
        let barFrame = tabBar.frame
        let bounds = view.bounds
        guard barFrame.height > 0,
              barFrame.minY > bounds.midY,
              bounds.maxY > barFrame.minY else {
            setBottomClearance(0)
            return
        }
        let clearance = bounds.maxY - barFrame.minY
        var contentExtra: CGFloat = 0
        for child in viewControllers ?? [] {
            let base: CGFloat
            if child.isViewLoaded {
                base = max(
                    0,
                    child.view.safeAreaInsets.bottom - child.additionalSafeAreaInsets.bottom
                )
            } else {
                base = max(0, view.safeAreaInsets.bottom)
            }
            let extra = max(0, clearance - base)
            contentExtra = max(contentExtra, extra)
            if abs(child.additionalSafeAreaInsets.bottom - extra) > 0.5 {
                child.additionalSafeAreaInsets.bottom = extra
            }
        }
        // Compose draws the scroll lists, and UIKit's additional safe area does
        // not always reach WindowInsets.safeDrawing. Tell the shared screens how
        // much is still covered; IosTabChrome feeds their content padding.
        reportTabClearance(contentExtra)
    }

    private func reportTabClearance(_ extra: CGFloat) {
        let value = extra > 0 ? extra + 8 : 0
        guard abs(value - lastReportedTabClearance) > 0.5 else { return }
        lastReportedTabClearance = value
        IosTabChromeKt.setTabBarClearance(points: Double(value))
    }

    private func setBottomClearance(_ value: CGFloat) {
        for child in viewControllers ?? [] where child.additionalSafeAreaInsets.bottom != value {
            child.additionalSafeAreaInsets.bottom = value
        }
        reportTabClearance(value)
    }

    /// The writing flow may ask for portrait or landscape; Auto leaves the
    /// device in charge and iPad ignores the lock so multitasking still works.
    func applyOrientation() {
        setNeedsUpdateOfSupportedInterfaceOrientations()
        guard OrientationPolicy.shared.isPhone,
              let scene = view.window?.windowScene else { return }
        let preferences = UIWindowScene.GeometryPreferences.iOS(
            interfaceOrientations: supportedInterfaceOrientations
        )
        scene.requestGeometryUpdate(preferences) { _ in }
    }

    /// Tapping the already-selected tab returns that tab to its root, the
    /// standard iOS tab-bar behaviour. A presented sheet, the first-run
    /// onboarding, or an immersive flow (quest, review) owns the screen, so a
    /// second tap must not tear down the state behind it.
    func tabBarController(
        _ tabBarController: UITabBarController,
        shouldSelect viewController: UIViewController
    ) -> Bool {
        shouldSelect(viewController)
    }

    func tabBarController(
        _ tabBarController: UITabBarController,
        didSelect viewController: UIViewController
    ) {
        applyOrientation()
    }

    /// Sidebar mode reports selection through the iOS 18 tab objects as well.
    /// Route them through the same reselect-to-root rule.
    @available(iOS 18.0, *)
    func tabBarController(
        _ tabBarController: UITabBarController,
        shouldSelectTab tab: UITab
    ) -> Bool {
        guard let viewController = tab.viewController else { return true }
        return shouldSelect(viewController)
    }

    @available(iOS 18.0, *)
    func tabBarController(
        _ tabBarController: UITabBarController,
        didSelectTab selectedTab: UITab,
        previousTab: UITab?
    ) {
        applyOrientation()
    }

    private func shouldSelect(_ viewController: UIViewController) -> Bool {
        guard selectedViewController === viewController else {
            return true
        }
        guard presentedViewController == nil,
              !onboardingHidden,
              !immersiveHidden,
              let navigation = viewController as? UINavigationController,
              navigation.viewControllers.count > 1,
              navigation.transitionCoordinator == nil
        else {
            return false
        }
        navigation.popToRootViewController(animated: true)
        return false
    }
}

/// The iPad destination sidebar. UIKit's iOS 18 sidebar mode still presents
/// itself as a dimmed glass sheet over a full-bleed Compose view on iPadOS 26,
/// so the shell owns a native left rail instead. The five navigation stacks
/// are the same ones iPhone uses; only the chrome differs.
final class BihuaPadShellController: UIViewController, BihuaShell {
    private var controllers: [UINavigationController] = []
    private var titles: [String] = []
    private var icons: [String] = []
    private var selectedIndex = 0
    private var onboardingHidden = false
    private var immersiveHidden = false

    private let sidebar = UIView()
    private let content = UIView()
    private let sidebarStack = UIStackView()
    private let buttonsStack = UIStackView()
    private let titleLabel = UILabel()
    private let separator = UIView()
    private let compactWidth: CGFloat = 76
    private let regularWidth: CGFloat = 240
    private var sidebarWidth: NSLayoutConstraint!
    private var buttons: [UIButton] = []
    private var compactSidebar = false
    private var current: UINavigationController?

    override var supportedInterfaceOrientations: UIInterfaceOrientationMask {
        selectedNavigation?.supportedInterfaceOrientations ?? .all
    }

    override var shouldAutorotate: Bool { true }

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = BihuaChrome.background
        sidebar.backgroundColor = BihuaChrome.background
        content.backgroundColor = BihuaChrome.background

        titleLabel.text = "Bihua"
        titleLabel.font = UIFontMetrics(forTextStyle: .title2).scaledFont(
            for: .systemFont(ofSize: 22, weight: .semibold),
            maximumPointSize: 30
        )
        titleLabel.adjustsFontForContentSizeCategory = true
        titleLabel.textColor = BihuaChrome.tint

        buttonsStack.axis = .vertical
        buttonsStack.spacing = 4
        buttonsStack.alignment = .fill

        sidebarStack.axis = .vertical
        sidebarStack.spacing = 14
        sidebarStack.alignment = .fill
        sidebarStack.translatesAutoresizingMaskIntoConstraints = false
        sidebarStack.addArrangedSubview(titleLabel)
        sidebarStack.addArrangedSubview(buttonsStack)

        sidebar.translatesAutoresizingMaskIntoConstraints = false
        content.translatesAutoresizingMaskIntoConstraints = false
        separator.translatesAutoresizingMaskIntoConstraints = false
        separator.backgroundColor = .separator
        sidebar.addSubview(sidebarStack)
        sidebar.addSubview(separator)
        view.addSubview(sidebar)
        view.addSubview(content)

        sidebarWidth = sidebar.widthAnchor.constraint(equalToConstant: regularWidth)
        NSLayoutConstraint.activate([
            sidebar.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            sidebar.topAnchor.constraint(equalTo: view.topAnchor),
            sidebar.bottomAnchor.constraint(equalTo: view.bottomAnchor),
            sidebarWidth,
            content.leadingAnchor.constraint(equalTo: sidebar.trailingAnchor),
            content.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            content.topAnchor.constraint(equalTo: view.topAnchor),
            content.bottomAnchor.constraint(equalTo: view.bottomAnchor),
            sidebarStack.topAnchor.constraint(
                equalTo: sidebar.safeAreaLayoutGuide.topAnchor,
                constant: 16
            ),
            sidebarStack.leadingAnchor.constraint(equalTo: sidebar.leadingAnchor, constant: 12),
            sidebarStack.trailingAnchor.constraint(equalTo: sidebar.trailingAnchor, constant: -12),
            sidebarStack.bottomAnchor.constraint(
                lessThanOrEqualTo: sidebar.safeAreaLayoutGuide.bottomAnchor,
                constant: -12
            ),
            separator.trailingAnchor.constraint(equalTo: sidebar.trailingAnchor),
            separator.topAnchor.constraint(equalTo: sidebar.topAnchor),
            separator.bottomAnchor.constraint(equalTo: sidebar.bottomAnchor),
            separator.widthAnchor.constraint(equalToConstant: 0.5),
        ])
        rebuildButtons()
        showSelected()
        applyChrome()
    }

    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        let compact = view.bounds.width < 700
        if compact != compactSidebar {
            compactSidebar = compact
            applyResponsiveSidebar()
        }
        applyChrome()
    }

    var selectedNavigation: UINavigationController? {
        controllers.indices.contains(selectedIndex) ? controllers[selectedIndex] : nil
    }

    func setControllers(
        _ controllers: [UINavigationController],
        titles: [String],
        icons: [String]
    ) {
        self.controllers = controllers
        self.titles = titles
        self.icons = icons
        if isViewLoaded {
            rebuildButtons()
            showSelected()
        }
    }

    func select(route: String) {
        guard let index = bihuaRoutes.firstIndex(of: route) else { return }
        select(index: index)
    }

    func select(index: Int) {
        guard controllers.indices.contains(index) else { return }
        if index == selectedIndex {
            guard
                presentedViewController == nil,
                !onboardingHidden,
                !immersiveHidden,
                let navigation = selectedNavigation as? RootNavigationController,
                navigation.viewControllers.count > 1,
                navigation.transitionCoordinator == nil
            else { return }
            navigation.popToRootViewController(animated: true)
            return
        }
        selectedIndex = index
        applySelection()
        showSelected()
        applyOrientation()
    }

    func popCurrent() {
        guard let navigation = selectedNavigation else { return }
        if let root = navigation as? RootNavigationController {
            guard root.popOnce() else { return }
        } else {
            navigation.popViewController(animated: true)
        }
        navigation.view.backgroundColor = BihuaChrome.background
        navigation.viewControllers.forEach { $0.view.isHidden = false }
        setImmersiveHidden(false)
        view.backgroundColor = BihuaChrome.background
        applyOrientation()
    }

    func setOnboardingHidden(_ hidden: Bool) {
        onboardingHidden = hidden
        applyChrome()
    }

    func setImmersiveHidden(_ hidden: Bool) {
        immersiveHidden = hidden
        applyChrome()
    }

    func reassertChrome() {
        applyChrome()
    }

    func applyOrientation() {
        setNeedsUpdateOfSupportedInterfaceOrientations()
    }

    func applyTabTint(force: Bool) {
        applySelection()
    }

    func applyTheme(dark: Bool) {
        let style: UIUserInterfaceStyle = dark ? .dark : .light
        let traits = UITraitCollection(userInterfaceStyle: style)
        let ink = BihuaChrome.tint.resolvedColor(with: traits)
        let paper = BihuaChrome.background.resolvedColor(with: traits)
        let title = ink
        overrideUserInterfaceStyle = style
        view.tintColor = ink
        view.backgroundColor = paper
        sidebar.backgroundColor = paper
        content.backgroundColor = paper
        titleLabel.textColor = title
        applySelection()
        controllers.forEach { navigation in
            navigation.overrideUserInterfaceStyle = style
            BihuaTabBarController.applyNavigationTheme(
                navigation,
                style: style,
                title: title
            )
        }
    }

    private func rebuildButtons() {
        buttons.forEach { $0.removeFromSuperview() }
        buttons.removeAll()
        for index in titles.indices {
            let button = makeButton(
                title: titles[index],
                icon: icons.indices.contains(index) ? icons[index] : "circle",
                index: index
            )
            buttons.append(button)
            buttonsStack.addArrangedSubview(button)
        }
        applyResponsiveSidebar()
        applySelection()
    }

    private func makeButton(title: String, icon: String, index: Int) -> UIButton {
        var configuration = UIButton.Configuration.plain()
        configuration.title = title
        configuration.image = UIImage(systemName: icon)
        configuration.imagePadding = 12
        configuration.contentInsets = NSDirectionalEdgeInsets(
            top: 12,
            leading: 14,
            bottom: 12,
            trailing: 12
        )
        configuration.baseForegroundColor = BihuaChrome.tint
        configuration.titleTextAttributesTransformer = UIConfigurationTextAttributesTransformer {
            incoming in
            var outgoing = incoming
            // Navigation chrome follows Dynamic Type but caps like the native
            // tab bar; a 3x "Characters" would truncate inside the rail.
            outgoing.font = UIFontMetrics(forTextStyle: .body).scaledFont(
                for: .systemFont(ofSize: 17, weight: .regular),
                maximumPointSize: 22
            )
            return outgoing
        }
        configuration.background.cornerRadius = 14
        let button = UIButton(configuration: configuration)
        button.contentHorizontalAlignment = .leading
        button.accessibilityLabel = title
        button.tag = index
        button.heightAnchor.constraint(greaterThanOrEqualToConstant: 48).isActive = true
        button.addAction(
            UIAction { [weak self] _ in self?.select(index: index) },
            for: .touchUpInside
        )
        return button
    }

    private func applyResponsiveSidebar() {
        sidebarWidth.constant = compactSidebar ? compactWidth : regularWidth
        titleLabel.isHidden = compactSidebar
        sidebarStack.spacing = compactSidebar ? 4 : 14
        for button in buttons {
            guard var configuration = button.configuration else { continue }
            let title = button.accessibilityLabel
            configuration.title = compactSidebar ? nil : title
            configuration.imagePadding = compactSidebar ? 0 : 12
            configuration.contentInsets = NSDirectionalEdgeInsets(
                top: 12,
                leading: compactSidebar ? 12 : 14,
                bottom: 12,
                trailing: compactSidebar ? 12 : 12
            )
            button.configuration = configuration
            button.contentHorizontalAlignment = compactSidebar ? .center : .leading
        }
    }

    private func applyChrome() {
        let hidden = onboardingHidden || immersiveHidden
        let width = hidden ? 0 : (compactSidebar ? compactWidth : regularWidth)
        var changed = false
        if sidebar.isHidden != hidden {
            sidebar.isHidden = hidden
            separator.isHidden = hidden
            changed = true
        }
        if sidebarWidth.constant != width {
            sidebarWidth.constant = width
            changed = true
        }
        if changed {
            view.setNeedsLayout()
        }
    }

    private func applySelection() {
        let traits = UITraitCollection(userInterfaceStyle: overrideUserInterfaceStyle)
        let ink = BihuaChrome.tint.resolvedColor(with: traits)
        let soft = BihuaChrome.unselectedTint.resolvedColor(with: traits)
        for (index, button) in buttons.enumerated() {
            guard var configuration = button.configuration else { continue }
            let selected = index == selectedIndex
            configuration.baseForegroundColor = selected ? ink : soft
            configuration.background.backgroundColor = selected
                ? ink.withAlphaComponent(0.14)
                : .clear
            button.configuration = configuration
            button.isSelected = selected
        }
    }

    private func showSelected() {
        guard let navigation = selectedNavigation else { return }
        if current === navigation { return }
        current?.willMove(toParent: nil)
        current?.view.removeFromSuperview()
        current?.removeFromParent()
        addChild(navigation)
        navigation.view.frame = content.bounds
        navigation.view.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        content.addSubview(navigation.view)
        navigation.didMove(toParent: self)
        current = navigation
    }
}

/// The native tab shell applies the learner's writing-flow orientation only to
/// Practice, lessons, word practice, and spell quest. Auto leaves the device in
/// charge, and iPad always keeps every orientation so multitasking and Stage
/// Manager keep working.
final class OrientationPolicy {
    static let shared = OrientationPolicy()
    /// "auto", "landscape", or "portrait", mirrored from the shared settings.
    var setting = "auto"

    var isPhone: Bool { UIDevice.current.userInterfaceIdiom == .phone }

    func isWritingFlow(_ route: String?) -> Bool {
        guard let route else { return false }
        return route == "practice"
            || route.hasPrefix("practice/")
            || route == "review"
            || route == "word-practice"
            || route == "quest"
    }

    func mask(for route: String?) -> UIInterfaceOrientationMask {
        guard isPhone else { return .all }
        guard isWritingFlow(route) else { return .allButUpsideDown }
        switch setting {
        case "landscape": return .landscape
        case "portrait": return .portrait
        default: return .allButUpsideDown
        }
    }
}

/// A navigation stack that hides its bar only at the tab root, so Home keeps
/// its own header but a pushed review still gets a native back button.
final class RootNavigationController: UINavigationController,
    UINavigationControllerDelegate, UIGestureRecognizerDelegate {
    var hidesBarAtRoot = false
    /// A full-screen game or reader hides the native bar even when pushed.
    weak var immersiveController: UIViewController?
    /// Screens that draw their own back or close control hide the native bar,
    /// so a page never shows two arrows with only one of them working.
    private var hidesBarByController: [ObjectIdentifier: Bool] = [:]
    /// The tab shell uses this to keep its chrome in step with the top screen.
    var onTopControllerChanged: ((UIViewController?) -> Void)?
    private var routeByController: [ObjectIdentifier: String] = [:]

    /// The iPadOS 26 navigation transition also installs a parallax pan on the
    /// controller's view. Route it through the same edge guard so a horizontal
    /// writing stroke cannot start a back transition.
    private func installPopGuards() {
        for gesture in view.gestureRecognizers ?? [] where gesture is UIPanGestureRecognizer {
            if gesture === interactivePopGestureRecognizer { continue }
            gesture.delegate = self
        }
    }

    private var lastPopAt: CFTimeInterval = 0

    /// Pop at most once per gesture burst. A second tap on a closing page used
    /// to pop the page underneath it as well.
    @discardableResult
    func popOnce() -> Bool {
        guard viewControllers.count > 1 else { return false }
        let now = CACurrentMediaTime()
        guard now - lastPopAt > 0.4 else { return false }
        lastPopAt = now
        popViewController(animated: true)
        return true
    }

    func register(_ controller: UIViewController, route: String) {
        routeByController[ObjectIdentifier(controller)] = route
        hidesBarByController[ObjectIdentifier(controller)] = Self.ownsBackControl(route)
    }

    /// Routes whose Compose screen already draws its own back or close control.
    static func ownsBackControl(_ route: String) -> Bool {
        route == "word-practice" || route == "mnemonic" ||
            route == "paper-list" || route.hasPrefix("paper/") ||
            route == "drill-list" || route.hasPrefix("drill/") ||
            route.hasPrefix("compare/")
    }

    private var currentRoute: String? {
        viewControllers.last.flatMap { routeByController[ObjectIdentifier($0)] }
    }

    override var supportedInterfaceOrientations: UIInterfaceOrientationMask {
        OrientationPolicy.shared.mask(for: currentRoute)
    }

    override var shouldAutorotate: Bool { true }

    override func viewDidLoad() {
        super.viewDidLoad()
        delegate = self
        // Keep the edge swipe aligned with the visible navigation bar. The
        // default delegate disables it while the bar is hidden, which would
        // strand the learner on a pushed review or character page.
        interactivePopGestureRecognizer?.delegate = self
    }

    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        // A navigation transition can replace the gesture delegate with the
        // system one. Re-assert ours so the edge guard below always runs.
        if interactivePopGestureRecognizer?.delegate !== self {
            interactivePopGestureRecognizer?.delegate = self
        }
        installPopGuards()
        // Interactive pops do not always deliver a final didShow before the
        // tab bar is recomputed. Reconcile the chrome here as well.
        if let immersiveController, !viewControllers.contains(immersiveController) {
            self.immersiveController = nil
        }
        onTopControllerChanged?(topViewController)
    }

    func navigationController(
        _ navigationController: UINavigationController,
        willShow viewController: UIViewController,
        animated: Bool
    ) {
        let atRoot = viewController === viewControllers.first
        let immersive = viewController === immersiveController
        let ownsBack = hidesBarByController[ObjectIdentifier(viewController)] ?? false
        let hidden = immersive || (hidesBarAtRoot && atRoot) || ownsBack
        // A screen with its own header should not animate the bar away after
        // the push; the same frame must already be full-bleed.
        setNavigationBarHidden(hidden, animated: animated && !ownsBack)
    }

    func navigationController(
        _ navigationController: UINavigationController,
        didShow viewController: UIViewController,
        animated: Bool
    ) {
        // Never let the root be popped by the edge gesture, even after a
        // cancelled transition.
        interactivePopGestureRecognizer?.isEnabled = viewControllers.count > 1
        interactivePopGestureRecognizer?.delegate = self
        viewControllers.forEach { $0.view.isHidden = false }
        onTopControllerChanged?(topViewController)
        (navigationController.tabBarController as? BihuaTabBarController)?.applyOrientation()
    }

    func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        guard viewControllers.count > 1, transitionCoordinator == nil else { return false }
        // The quest has its own one-step back (book, cast, then road). Letting
        // the native edge gesture pop the whole route threw away the chapter.
        if currentRoute == "quest" { return false }
        // The interactive pop must start at the screen edge. Otherwise a
        // horizontal finger stroke on the writing canvas is stolen by the
        // navigation gesture and the learner is thrown back a screen.
        let location = gestureRecognizer.location(in: view)
        return location.x <= 24
    }

    func gestureRecognizer(
        _ gestureRecognizer: UIGestureRecognizer,
        shouldReceive touch: UITouch
    ) -> Bool {
        // Reject a mid-screen touch before a back recognizer can start. On
        // iPadOS 26 the parallax transition pan otherwise begins anywhere over
        // the Compose writing canvas, so a rightward stroke pops the page.
        guard gestureRecognizer is UIPanGestureRecognizer else { return true }
        if gestureRecognizer.view === view {
            return touch.location(in: view).x <= 24
        }
        return true
    }

    func gestureRecognizer(
        _ gestureRecognizer: UIGestureRecognizer,
        shouldRecognizeSimultaneouslyWith other: UIGestureRecognizer
    ) -> Bool {
        true
    }
}

private final class DocumentPickerHost {
    var delegate: DocumentPickerDelegate?
}

private final class DocumentPickerDelegate: NSObject, UIDocumentPickerDelegate {
    func documentPicker(
        _ controller: UIDocumentPickerViewController,
        didPickDocumentsAt urls: [URL]
    ) {
        IosFileImportKt.deliverFilePickerPath(path: urls.first?.path)
    }

    func documentPickerWasCancelled(_ controller: UIDocumentPickerViewController) {
        IosFileImportKt.deliverFilePickerPath(path: nil)
    }
}
