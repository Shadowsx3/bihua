import SwiftUI
import UIKit
import UniformTypeIdentifiers
import BihuaKit

/// A navigation-bar control with the HIG's 44pt minimum even when the compact
/// iOS 26 bar only reserves 36pt of height. Both the hit test and the
/// accessibility frame grow around the glyph; the visual circle is unchanged.
final class BihuaBarButton: UIButton {
    private let minimumTarget: CGFloat = 44

    override func point(inside point: CGPoint, with event: UIEvent?) -> Bool {
        let dx = max(0, minimumTarget - bounds.width) / 2
        let dy = max(0, minimumTarget - bounds.height) / 2
        return bounds.insetBy(dx: -dx, dy: -dy).contains(point)
    }

    override var accessibilityFrame: CGRect {
        get {
            let frame = super.accessibilityFrame
            let dx = max(0, minimumTarget - frame.width) / 2
            let dy = max(0, minimumTarget - frame.height) / 2
            return frame.insetBy(dx: -dx, dy: -dy)
        }
        set { super.accessibilityFrame = newValue }
    }
}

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

/// The native iPhone/iPad shell. UITabBarController keeps the tab stacks and
/// UINavigationController keeps the push history; each screen inside is the
/// shared Compose content, never a second Compose tab bar.
struct RootTabsView: UIViewControllerRepresentable {
    /// Keeps the Compose layer in step with the system Reduce Motion switch,
    /// including changes made while the app is in the foreground.
    final class Coordinator {
        private var observer: NSObjectProtocol?

        init() {
            apply()
            observer = NotificationCenter.default.addObserver(
                forName: UIAccessibility.reduceMotionStatusDidChangeNotification,
                object: nil,
                queue: .main
            ) { [weak self] _ in
                self?.apply()
            }
        }

        deinit {
            if let observer {
                NotificationCenter.default.removeObserver(observer)
            }
        }

        private func apply() {
            IosAccessibility.shared.setSystemReduceMotion(enabled: UIAccessibility.isReduceMotionEnabled)
        }
    }

    func makeCoordinator() -> Coordinator { Coordinator() }

    func makeUIViewController(context: Context) -> BihuaTabBarController {
        let controller = BihuaTabBarController()
        controller.delegate = controller
        let pickerHost = DocumentPickerHost()
        let routes = ["home", "characters", "practice", "progress", "settings"]
        let select: (String) -> Void = { [weak controller] route in
            guard let controller, let index = routes.firstIndex(of: route) else { return }
            controller.selectedIndex = index
            controller.applyOrientation()
        }
        let presentTour: () -> Void = { [weak controller] in
            guard let controller, controller.presentedViewController == nil else { return }
            let tour = MainViewControllerKt.TourOverlayViewController(
                onSelectTab: select,
                onClose: { [weak controller] in
                    controller?.dismiss(animated: false)
                }
            )
            tour.modalPresentationStyle = .overFullScreen
            tour.view.backgroundColor = .clear
            tour.view.isOpaque = false
            controller.present(tour, animated: false)
        }
        let pop: () -> Void = { [weak controller] in
            let navigation = controller?.selectedViewController as? UINavigationController
            navigation?.popViewController(animated: true)
            navigation?.view.backgroundColor = UIColor(red: 0.984, green: 0.976, blue: 0.937, alpha: 1)
            navigation?.viewControllers.forEach { $0.view.isHidden = false }
            controller?.setImmersiveHidden(false)
            controller?.view.backgroundColor = UIColor(red: 0.984, green: 0.976, blue: 0.937, alpha: 1)
            controller?.applyOrientation()
        }
        let shareFile: (String) -> Void = { [weak controller] path in
            guard
                let controller,
                let navigation = controller.selectedViewController as? UINavigationController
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
            navigation.present(activity, animated: true)
        }
        let saveFile: (String) -> Void = { [weak controller] path in
            guard
                let controller,
                let navigation = controller.selectedViewController as? UINavigationController
            else { return }
            let picker = UIDocumentPickerViewController(
                forExporting: [URL(fileURLWithPath: path)],
                asCopy: true
            )
            navigation.present(picker, animated: true)
        }
        let shareText: (String, String) -> Void = { [weak controller] subject, body in
            guard
                let controller,
                let navigation = controller.selectedViewController as? UINavigationController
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
        let speechUnavailable: (String) -> Void = { [weak controller] message in
            guard let controller else { return }
            let alert = UIAlertController(
                title: "Voice unavailable",
                message: message,
                preferredStyle: .alert
            )
            alert.addAction(UIAlertAction(title: "OK", style: .default))
            controller.present(alert, animated: true)
        }
        let renderProgressPdf: (String) -> Void = { [weak controller] path in            guard let controller else { return }
            if let pdf = ProgressPdfRenderer.make(from: path) {
                shareFile(pdf)
            } else {
                let alert = UIAlertController(
                    title: "Could not create the PDF",
                    message: "The report data was not readable.",
                    preferredStyle: .alert
                )
                alert.addAction(UIAlertAction(title: "OK", style: .default))
                controller.present(alert, animated: true)
            }
        }
        let renderWorksheetPdf: (String) -> Void = { [weak controller] path in
            guard let controller else { return }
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
                controller.present(alert, animated: true)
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
        let onboardingChanged: (KotlinBoolean) -> Void = { [weak controller] visible in
            controller?.setOnboardingHidden(visible.boolValue)
        }
        let requestFilePicker: () -> Void = { [weak controller] in
            guard
                let controller,
                let navigation = controller.selectedViewController as? UINavigationController
            else { return }
            let picker = UIDocumentPickerViewController(
                forOpeningContentTypes: [.json, .plainText, .commaSeparatedText, .tabSeparatedText],
                asCopy: true
            )
            let delegate = DocumentPickerDelegate()
            pickerHost.delegate = delegate
            picker.delegate = delegate
            navigation.present(picker, animated: true)
        }
        let applyTheme: (KotlinBoolean) -> Void = { [weak controller] dark in
            let isDark = dark.boolValue
            let style: UIUserInterfaceStyle = isDark ? .dark : .light
            let title = isDark ? BihuaChrome.darkInk : BihuaChrome.ink
            controller?.overrideUserInterfaceStyle = style
            controller?.view.tintColor = BihuaChrome.tint
            controller?.tabBar.tintColor = BihuaChrome.tint
            controller?.tabBar.unselectedItemTintColor = BihuaChrome.unselectedTint
            controller?.tabBar.standardAppearance = BihuaChrome.tabBarAppearance()
            controller?.tabBar.scrollEdgeAppearance = BihuaChrome.tabBarAppearance()
            controller?.applyTabTint(force: true)
            controller?.viewControllers?.forEach { child in
                child.overrideUserInterfaceStyle = style
                guard let navigation = child as? UINavigationController else { return }
                navigation.overrideUserInterfaceStyle = style
                navigation.navigationBar.overrideUserInterfaceStyle = style
                navigation.navigationBar.tintColor = BihuaChrome.tint
                let appearance = UINavigationBarAppearance()
                appearance.configureWithDefaultBackground()
                appearance.largeTitleTextAttributes = [.foregroundColor: title]
                appearance.titleTextAttributes = [.foregroundColor: title]
                navigation.navigationBar.standardAppearance = appearance
                navigation.navigationBar.scrollEdgeAppearance = appearance
                // Custom bar-button items (for example the Characters
                // Dictionary button) keep their own tint; the generated back
                // chevron follows the navigation bar tint.
                navigation.viewControllers.forEach { screen in
                    screen.navigationItem.leftBarButtonItem?.tintColor = BihuaChrome.tint
                    screen.navigationItem.rightBarButtonItem?.tintColor = BihuaChrome.tint
                    screen.navigationItem.backBarButtonItem?.tintColor = BihuaChrome.tint
                }
            }
        }
        let orientationSetting: (String) -> Void = { [weak controller] value in
            OrientationPolicy.shared.setting = value
            controller?.applyOrientation()
        }
        var push: ((String) -> Void)!
        push = { [weak controller] route in
            guard
                let controller,
                let navigation = controller.selectedViewController as? UINavigationController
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
            // iPadOS 18+ uses a floating/top tab bar; hidesBottomBarWhenPushed
            // is not enough. Drive the tab bar controller's own hidden API.
            controller.setImmersiveHidden(immersive)
            (navigation as? RootNavigationController)?.immersiveController = immersive ? screen : nil
            if route == "quest" {
                let night = BihuaChrome.night
                screen.overrideUserInterfaceStyle = .dark
                screen.view.backgroundColor = night
                navigation.view.backgroundColor = night
                controller.view.backgroundColor = night
                navigation.viewControllers.last?.view.isHidden = true
            }
            (navigation as? RootNavigationController)?.register(screen, route: route)
            navigation.pushViewController(screen, animated: true)
            if let coordinator = navigation.transitionCoordinator {
                coordinator.animate(alongsideTransition: nil) { _ in
                    controller.reassertChrome()
                }
            } else {
                controller.reassertChrome()
            }
            controller.applyOrientation()
        }
        controller.viewControllers = [
            tab(title: "Home", icon: "house.fill", route: "home", hidesBar: true, onSelect: select, onPush: push, onThemeChange: applyTheme, onShareFile: shareFile, onShareText: shareText, onRequestFilePicker: requestFilePicker, onOnboardingChanged: onboardingChanged, onRenderProgressPdf: renderProgressPdf, onRenderWorksheetPdf: renderWorksheetPdf, onRequestInkCheck: inkCheck, onRequestInkModel: inkModel, onShowTour: presentTour, onOrientationSetting: orientationSetting, onSpeechUnavailable: speechUnavailable),
            tab(title: "Characters", icon: "square.grid.2x2.fill", route: "characters", hidesBar: false, onSelect: select, onPush: push, onThemeChange: applyTheme, onShareFile: shareFile, onShareText: shareText, onRequestFilePicker: requestFilePicker, onOnboardingChanged: onboardingChanged, onRenderProgressPdf: renderProgressPdf, onRenderWorksheetPdf: renderWorksheetPdf, onRequestInkCheck: inkCheck, onRequestInkModel: inkModel, onShowTour: presentTour, onOrientationSetting: orientationSetting, onSpeechUnavailable: speechUnavailable),
            tab(title: "Practice", icon: "paintbrush.pointed.fill", route: "practice", hidesBar: true, onSelect: select, onPush: push, onThemeChange: applyTheme, onShareFile: shareFile, onShareText: shareText, onRequestFilePicker: requestFilePicker, onOnboardingChanged: onboardingChanged, onRenderProgressPdf: renderProgressPdf, onRenderWorksheetPdf: renderWorksheetPdf, onRequestInkCheck: inkCheck, onRequestInkModel: inkModel, onShowTour: presentTour, onOrientationSetting: orientationSetting, onSpeechUnavailable: speechUnavailable),
            tab(title: "Progress", icon: "chart.bar.xaxis", route: "progress", hidesBar: true, onSelect: select, onPush: push, onThemeChange: applyTheme, onShareFile: shareFile, onShareText: shareText, onRequestFilePicker: requestFilePicker, onOnboardingChanged: onboardingChanged, onRenderProgressPdf: renderProgressPdf, onRenderWorksheetPdf: renderWorksheetPdf, onRequestInkCheck: inkCheck, onRequestInkModel: inkModel, onShowTour: presentTour, onOrientationSetting: orientationSetting, onSpeechUnavailable: speechUnavailable),
            tab(title: "Settings", icon: "gearshape.fill", route: "settings", hidesBar: true, onSelect: select, onPush: push, onThemeChange: applyTheme, onShareFile: shareFile, onShareText: shareText, onRequestFilePicker: requestFilePicker, onOnboardingChanged: onboardingChanged, onRenderProgressPdf: renderProgressPdf, onRenderWorksheetPdf: renderWorksheetPdf, onRequestInkCheck: inkCheck, onRequestInkModel: inkModel, onShowTour: presentTour, onOrientationSetting: orientationSetting, onSpeechUnavailable: speechUnavailable),

        ]

        for case let navigation as RootNavigationController in controller.viewControllers ?? [] {
            navigation.onTopControllerChanged = { [weak navigation, weak controller] top in
                let immersive: Bool
                if let top, let navigation {
                    immersive = top === navigation.immersiveController
                } else {
                    immersive = false
                }
                controller?.setImmersiveHidden(immersive)
            }
        }

        controller.tabBar.tintColor = BihuaChrome.tint
        controller.tabBar.unselectedItemTintColor = BihuaChrome.unselectedTint
        controller.tabBar.standardAppearance = BihuaChrome.tabBarAppearance()
        controller.tabBar.scrollEdgeAppearance = BihuaChrome.tabBarAppearance()
        // The iPadOS 26 top tab bar is not a UITabBar, so it ignores both the
        // item appearance and the tabBar tint. It reads the controller view's
        // tint; give it the same dynamic ink so the selected label stays
        // readable on the tinted pill in dark mode.
        controller.view.tintColor = BihuaChrome.tint
        controller.view.backgroundColor = BihuaChrome.paper
        controller.applyTabTint(force: true)
        #if DEBUG
        // Screenshot and QA helper: `-tab 2` opens that tab; `-push
        // character/SIMPLIFIED:爱` opens a detail route.
        let args = ProcessInfo.processInfo.arguments
        if let index = args.firstIndex(of: "-tab"), index + 1 < args.count,
           let selected = Int(args[index + 1]), selected < controller.viewControllers?.count ?? 0 {
            controller.selectedIndex = selected
        }
        if let index = args.firstIndex(of: "-push"), index + 1 < args.count {
            let route = args[index + 1]
            DispatchQueue.main.async { push(route) }
        }
        #endif
        return controller
    }

    func updateUIViewController(_ uiViewController: BihuaTabBarController, context: Context) {}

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
        // iPadOS 26 draws the top tab bar in the navigation-bar row. Left to
        // `.automatic`, the Characters root title is dropped there while the
        // Dictionary bar button survives, leaving the screen unnamed. Force
        // the large title for a visible root bar; pushed screens stay inline.
        screen.navigationItem.largeTitleDisplayMode = hidesBar ? .never : .always
        navigation.setViewControllers([screen], animated: false)
        navigation.navigationBar.prefersLargeTitles = true
        navigation.navigationBar.tintColor = BihuaChrome.tint
        navigation.setNavigationBarHidden(hidesBar, animated: false)
        navigation.tabBarItem = UITabBarItem(
            title: title,
            image: UIImage(systemName: icon),
            selectedImage: UIImage(systemName: icon)
        )
        if route == "characters" {
            // A plain UIBarButtonItem image only reserves its 17pt glyph (36pt
            // total in the accessibility tree). Give the Dictionary action a
            // real 44×44pt custom view so the semantic and touch targets meet
            // the HIG minimum.
            let dictionaryButton = BihuaBarButton(type: .system)
            dictionaryButton.translatesAutoresizingMaskIntoConstraints = false
            dictionaryButton.setImage(
                UIImage(systemName: "character.book.closed.fill"),
                for: .normal
            )
            dictionaryButton.tintColor = BihuaChrome.tint
            dictionaryButton.accessibilityLabel = "Dictionary"
            NSLayoutConstraint.activate([
                dictionaryButton.widthAnchor.constraint(equalToConstant: 44),
                dictionaryButton.heightAnchor.constraint(equalToConstant: 44),
            ])
            dictionaryButton.addAction(
                UIAction { _ in onPush("dictionary") },
                for: .touchUpInside
            )
            let dictionary = UIBarButtonItem(customView: dictionaryButton)
            dictionary.accessibilityLabel = "Dictionary"
            screen.navigationItem.rightBarButtonItem = dictionary
        }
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
        if route.hasPrefix("practice/") { return "Practice" }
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
final class BihuaTabBarController: UITabBarController, UITabBarControllerDelegate {
    private var onboardingHidden = false
    private var immersiveHidden = false
    private var lastAppliedHidden: Bool?
    private var lastReportedTabClearance: CGFloat = -1

    override var supportedInterfaceOrientations: UIInterfaceOrientationMask {
        (selectedViewController as? RootNavigationController)?.supportedInterfaceOrientations
            ?? .allButUpsideDown
    }

    override var shouldAutorotate: Bool { true }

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
        guard tabBarController.selectedViewController === viewController else {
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

    func tabBarController(
        _ tabBarController: UITabBarController,
        didSelect viewController: UIViewController
    ) {
        applyOrientation()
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

    func register(_ controller: UIViewController, route: String) {
        routeByController[ObjectIdentifier(controller)] = route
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
        setNavigationBarHidden(immersive || (hidesBarAtRoot && atRoot), animated: animated)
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
