/*
 * Copyright (c) 2026, Tom Geiselmann (tomgapplicationsdevelopment@gmail.com)
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of this software
 * and associated documentation files (the "Software"), to deal in the Software without restriction,
 * including without limitation the rights to use, copy, modify, merge, publish, distribute,
 * sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies or
 * substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED,
 * INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY,WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN
 * CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package com.none.tom.exiferaser.imageProcessing.ui

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.DialogFragment
import androidx.navigation.fragment.navArgs
import coil.load
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.none.tom.exiferaser.R
import com.none.tom.exiferaser.core.util.FileUtilsKt
import com.none.tom.exiferaser.core.util.KEY_IMAGE_DISPLAY_NAME
import com.none.tom.exiferaser.core.util.KEY_IMAGE_DISPLAY_NAME_REQUEST
import com.none.tom.exiferaser.databinding.FragmentImageDisplayNameBinding

class ImageDisplayNameFragment : DialogFragment() {

    private val args: ImageDisplayNameFragmentArgs by navArgs()

    private var _binding: FragmentImageDisplayNameBinding? = null
    private val binding: FragmentImageDisplayNameBinding get() = _binding!!

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val request = args.navArgImageDisplayNameRequest
        _binding = FragmentImageDisplayNameBinding.inflate(layoutInflater)
        binding.image.load(request.uri) {
            error(R.drawable.ic_image_not_supported)
        }
        binding.displayNameLayout.suffixText = ".".plus(request.extension)
        binding.displayName.setText(request.displayName, TextView.BufferType.EDITABLE)
        binding.displayName.doOnTextChanged { _, _, _, _ -> validateDisplayName() }
        return MaterialAlertDialogBuilder(requireActivity())
            .setTitle(R.string.file_name)
            .setView(binding.root)
            .setPositiveButton(android.R.string.ok) { _, _ -> setResult(getDisplayName()) }
            .setNegativeButton(R.string.skip) { _, _ -> setResult(displayName = null) }
            .create()
            .apply {
                setCanceledOnTouchOutside(false)
                setOnShowListener {
                    validateDisplayName()
                    binding.displayName.run {
                        requestFocus()
                        setSelection(text?.length ?: 0)
                    }
                    window?.let { w ->
                        WindowCompat
                            .getInsetsController(w, binding.displayName)
                            .show(WindowInsetsCompat.Type.ime())
                    }
                }
            }
    }

    override fun onCancel(dialog: DialogInterface) {
        super.onCancel(dialog)
        setResult(displayName = null)
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        _binding = null
    }

    private fun getDisplayName() = binding.displayName.text?.trim()?.toString().orEmpty()

    private fun setResult(displayName: String?) {
        parentFragmentManager.setFragmentResult(
            KEY_IMAGE_DISPLAY_NAME,
            Bundle().apply {
                putParcelable(KEY_IMAGE_DISPLAY_NAME_REQUEST, args.navArgImageDisplayNameRequest)
                putString(KEY_IMAGE_DISPLAY_NAME, displayName)
            }
        )
    }

    private fun validateDisplayName() {
        val displayName = getDisplayName()
        val isValid = displayName.isNotEmpty() &&
            FileUtilsKt.isValidExtFilename(
                displayName.plus(binding.displayNameLayout.suffixText)
            )
        binding.displayNameLayout.error = if (isValid) {
            null
        } else {
            getString(R.string.file_name_invalid)
        }
        binding.displayNameLayout.isErrorEnabled = !isValid
        (dialog as? AlertDialog)?.getButton(DialogInterface.BUTTON_POSITIVE)?.isEnabled = isValid
    }
}
