package com.pe.losjardines.components.picker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.cValue
import kotlinx.cinterop.useContents
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import platform.Foundation.NSCalendar
import platform.Foundation.NSDate
import platform.Foundation.NSDateComponents
import platform.Foundation.NSOperatingSystemVersion
import platform.Foundation.NSProcessInfo
import platform.Foundation.timeIntervalSince1970
import platform.UIKit.NSLayoutConstraint
import platform.UIKit.UIAction
import platform.UIKit.UIAdaptivePresentationControllerDelegateProtocol
import platform.UIKit.UIApplication
import platform.UIKit.UIButton
import platform.UIKit.UIButtonConfiguration
import platform.UIKit.UIButtonConfigurationCornerStyleLarge
import platform.UIKit.UIColor
import platform.UIKit.UIDatePicker
import platform.UIKit.UIDatePickerMode
import platform.UIKit.UIDatePickerStyle
import platform.UIKit.UILayoutConstraintAxisHorizontal
import platform.UIKit.UIPresentationController
import platform.UIKit.UISceneActivationStateForegroundActive
import platform.UIKit.UISheetPresentationControllerDetent
import platform.UIKit.UIStackView
import platform.UIKit.UIStackViewDistributionFillEqually
import platform.UIKit.UIView
import platform.UIKit.UIViewController
import platform.UIKit.UIWindowScene
import platform.UIKit.presentationController
import platform.UIKit.sheetPresentationController
import platform.darwin.NSObject

private const val PICKER_HEIGHT = 200.0
private const val ACTIONS_HEIGHT = 50.0
private const val CONTENT_MARGIN = 16.0

private val BrandColor = UIColor(
    red = 0xEA / 255.0,
    green = 0x45 / 255.0,
    blue = 0x45 / 255.0,
    alpha = 1.0
)

private fun LocalDate.toNSDate(): NSDate {
    val calendar = NSCalendar.currentCalendar
    val components = NSDateComponents().apply {
        year = this@toNSDate.year.toLong()
        month = this@toNSDate.monthNumber.toLong()
        day = this@toNSDate.dayOfMonth.toLong()
    }
    return calendar.dateFromComponents(components) ?: NSDate()
}

private fun NSDate.toLocalDate(): LocalDate {
    val instant = Instant.fromEpochSeconds(
        this.timeIntervalSince1970.toLong()
    )
    return instant
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .date
}

private fun topMostViewController(): UIViewController? {
    val window = UIApplication.sharedApplication.connectedScenes
        .filterIsInstance<UIWindowScene>()
        .firstOrNull { it.activationState == UISceneActivationStateForegroundActive }
        ?.keyWindow
        ?: return null

    var controller = window.rootViewController
    while (controller?.presentedViewController != null) {
        controller = controller.presentedViewController
    }
    return controller
}

@OptIn(ExperimentalForeignApi::class)
private fun supportsCustomDetent(): Boolean =
    NSProcessInfo.processInfo.isOperatingSystemAtLeastVersion(
        cValue<NSOperatingSystemVersion> {
            majorVersion = 16
            minorVersion = 0
            patchVersion = 0
        }
    )
private class SheetDismissDelegate(
    private val onDismissed: () -> Unit
) : NSObject(), UIAdaptivePresentationControllerDelegateProtocol {
    override fun presentationControllerDidDismiss(presentationController: UIPresentationController) {
        onDismissed()
    }
}

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun NativeDatePicker(
    initialDate: LocalDate?,
    minDate: LocalDate?,
    maxDate: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val currentOnDateSelected by rememberUpdatedState(onDateSelected)
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    DisposableEffect(Unit) {
        val presenter = topMostViewController()

        if (presenter == null) {
            currentOnDismiss()
            return@DisposableEffect onDispose { }
        }

        val picker = UIDatePicker().apply {
            datePickerMode = UIDatePickerMode.UIDatePickerModeDate
            preferredDatePickerStyle = UIDatePickerStyle.UIDatePickerStyleWheels
            date = initialDate?.toNSDate() ?: NSDate()
            minimumDate = minDate?.toNSDate()
            maximumDate = maxDate?.toNSDate()
            translatesAutoresizingMaskIntoConstraints = false
        }

        val sheet = UIViewController(nibName = null, bundle = null)
        sheet.view.backgroundColor = UIColor.whiteColor

        var dismissedByUser = false

        val cancelButton = actionButton(
            title = "Cancelar",
            filled = false
        ) {
            dismissedByUser = true
            sheet.dismissViewControllerAnimated(true, null)
            currentOnDismiss()
        }

        val acceptButton = actionButton(
            title = "Aceptar",
            filled = true
        ) {
            dismissedByUser = true
            sheet.dismissViewControllerAnimated(true, null)
            currentOnDateSelected(picker.date.toLocalDate())
            currentOnDismiss()
        }

        val actions = UIStackView().apply {
            translatesAutoresizingMaskIntoConstraints = false
            axis = UILayoutConstraintAxisHorizontal
            distribution = UIStackViewDistributionFillEqually
            spacing = 12.0
            addArrangedSubview(cancelButton)
            addArrangedSubview(acceptButton)
        }

        sheet.view.addSubview(picker)
        sheet.view.addSubview(actions)

        val safeArea = sheet.view.safeAreaLayoutGuide

        NSLayoutConstraint.activateConstraints(listOf(
            picker.topAnchor.constraintEqualToAnchor(sheet.view.topAnchor, constant = CONTENT_MARGIN),
            picker.leadingAnchor.constraintEqualToAnchor(sheet.view.leadingAnchor),
            picker.trailingAnchor.constraintEqualToAnchor(sheet.view.trailingAnchor),

            picker.heightAnchor.constraintGreaterThanOrEqualToConstant(PICKER_HEIGHT),
            picker.bottomAnchor.constraintEqualToAnchor(actions.topAnchor, constant = 0.0),

            actions.bottomAnchor.constraintEqualToAnchor(safeArea.bottomAnchor, constant = 0.0),
            actions.leadingAnchor.constraintEqualToAnchor(safeArea.leadingAnchor, constant = CONTENT_MARGIN),
            actions.trailingAnchor.constraintEqualToAnchor(safeArea.trailingAnchor, constant = -CONTENT_MARGIN),
            actions.heightAnchor.constraintEqualToConstant(ACTIONS_HEIGHT)
        ))

        val dismissDelegate = SheetDismissDelegate {
            dismissedByUser = true
            currentOnDismiss()
        }
        sheet.presentationController?.delegate = dismissDelegate

        sheet.sheetPresentationController?.let { presentation ->
            val bottomInset = (presenter.view.window ?: presenter.view)
                .safeAreaInsets
                .useContents { bottom }
            val sheetHeight = CONTENT_MARGIN + PICKER_HEIGHT + CONTENT_MARGIN +
                    ACTIONS_HEIGHT + CONTENT_MARGIN + bottomInset

            presentation.detents = if (supportsCustomDetent()) {
                listOf(
                    UISheetPresentationControllerDetent.customDetentWithIdentifier(
                        identifier = "datePicker",
                        resolver = { sheetHeight }
                    )
                )
            } else {
                listOf(UISheetPresentationControllerDetent.mediumDetent())
            }

            presentation.prefersGrabberVisible = true
        }

        presenter.presentViewController(sheet, true, null)

        onDispose {
            dismissDelegate.hashCode()
            if (!dismissedByUser) sheet.dismissViewControllerAnimated(false, null)
        }
    }
}
private fun actionButton(
    title: String,
    filled: Boolean,
    onClick: () -> Unit
): UIView {
    val configuration = if (filled) {
        UIButtonConfiguration.filledButtonConfiguration()
    } else {
        UIButtonConfiguration.grayButtonConfiguration()
    }.apply {
        setTitle(title)
        cornerStyle = UIButtonConfigurationCornerStyleLarge
        if (filled) baseBackgroundColor = BrandColor
    }

    return UIButton.buttonWithConfiguration(
        configuration = configuration,
        primaryAction = UIAction.actionWithTitle(
            title = title,
            image = null,
            identifier = null
        ) { _ -> onClick() }
    )
}
