package ch.bretscherhochstrasser.cleanme.settings

import android.content.Context
import android.content.DialogInterface
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import ch.bretscherhochstrasser.cleanme.R
import ch.bretscherhochstrasser.cleanme.databinding.DialogCleanIntervalBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.threeten.bp.Duration

/**
 * Dialog to select the clean interval as hours and minutes.
 * Replaces the TimeDurationPickerDialog from mobi.upod:time-duration-picker,
 * which is no longer available since jcenter was shut down.
 */
class CleanIntervalPickerDialog(
    private val context: Context,
    private val initialInterval: Duration,
    private val onIntervalSet: (Duration) -> Unit
) {

    companion object {
        const val MAX_HOURS = 99
    }

    fun show(): AlertDialog {
        val binding = DialogCleanIntervalBinding.inflate(LayoutInflater.from(context))
        val initialHours = initialInterval.toHours().toInt().coerceIn(0, MAX_HOURS)
        val initialMinutes = (initialInterval.toMinutes() % 60).toInt()

        binding.numberPickerHours.apply {
            minValue = 0
            maxValue = MAX_HOURS
            value = initialHours
        }
        binding.numberPickerMinutes.apply {
            minValue = 0
            maxValue = 59
            value = initialMinutes
        }

        val dialog = MaterialAlertDialogBuilder(context)
            .setTitle(R.string.settings_dialog_clean_interval_title)
            .setView(binding.root)
            .setPositiveButton(android.R.string.ok) { _: DialogInterface, _: Int ->
                onIntervalSet(
                    Duration.ofHours(binding.numberPickerHours.value.toLong())
                        .plusMinutes(binding.numberPickerMinutes.value.toLong())
                )
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()

        // a clean interval of zero makes no sense, disable OK button in this case
        val updateOkButton = {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled =
                binding.numberPickerHours.value > 0 || binding.numberPickerMinutes.value > 0
        }
        binding.numberPickerHours.setOnValueChangedListener { _, _, _ -> updateOkButton() }
        binding.numberPickerMinutes.setOnValueChangedListener { _, _, _ -> updateOkButton() }
        updateOkButton()

        return dialog
    }
}
