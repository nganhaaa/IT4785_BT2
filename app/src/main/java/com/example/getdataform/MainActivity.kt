package com.example.getdataform

import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.widget.addTextChangedListener
import java.util.*

class MainActivity : AppCompatActivity() {

    // Khai báo các view theo ID trong XML mới
    private lateinit var inputFirstName: EditText
    private lateinit var inputLastName: EditText
    private lateinit var radioMale: RadioButton
    private lateinit var radioFemale: RadioButton
    private lateinit var inputBirthday: EditText
    private lateinit var btnSelectDate: Button
    private lateinit var calendarCard: CardView
    private lateinit var dateCalendar: CalendarView
    private lateinit var inputAddress: EditText
    private lateinit var inputEmail: EditText
    private lateinit var checkTerms: CheckBox
    private lateinit var btnRegister: Button

    private var isCalendarOpen = false
    private val normalColor = Color.WHITE
    private val errorColor = Color.parseColor("#FFCDD2")

    // Biến theo dõi trạng thái radio button
    private var isMaleSelected = false
    private var isFemaleSelected = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bindViews()
        setupInputs()
        setupRadioGroup()
        setupBirthdayCalendar()
        setupCheckbox()
        setupRegister()
    }

    private fun bindViews() {
        inputFirstName = findViewById(R.id.inputFirstName)
        inputLastName = findViewById(R.id.inputLastName)
        radioMale = findViewById(R.id.radioMale)
        radioFemale = findViewById(R.id.radioFemale)
        inputBirthday = findViewById(R.id.inputBirthday)
        btnSelectDate = findViewById(R.id.btnSelectDate)
        calendarCard = findViewById(R.id.calendarCard)
        dateCalendar = findViewById(R.id.dateCalendar)
        inputAddress = findViewById(R.id.inputAddress)
        inputEmail = findViewById(R.id.inputEmail)
        checkTerms = findViewById(R.id.checkTerms)
        btnRegister = findViewById(R.id.btnRegister)
    }

    private fun setupInputs() {
        // Không cho nhập thủ công ngày sinh
        inputBirthday.apply {
            showSoftInputOnFocus = false
            isFocusable = false
            isClickable = true
        }

        // Cấu hình các trường input
        inputFirstName.apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            setSingleLine(true)
        }

        inputLastName.apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            setSingleLine(true)
        }

        inputEmail.apply {
            inputType = InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            setSingleLine(true)
        }

        // Reset màu nền khi focus hoặc nhập
        val focusListener = View.OnFocusChangeListener { view, hasFocus ->
            if (hasFocus && view is EditText) {
                view.setBackgroundColor(normalColor)
            }
        }

        listOf(inputFirstName, inputLastName, inputBirthday, inputAddress, inputEmail)
            .forEach { editText ->
                editText.onFocusChangeListener = focusListener
                editText.addTextChangedListener { editText.setBackgroundColor(normalColor) }
            }
    }

    private fun setupRadioGroup() {
        radioMale.setOnClickListener {
            when {
                isMaleSelected -> {
                    radioMale.isChecked = false
                    isMaleSelected = false
                }
                else -> {
                    radioMale.isChecked = true
                    radioFemale.isChecked = false
                    isMaleSelected = true
                    isFemaleSelected = false
                }
            }
        }

        radioFemale.setOnClickListener {
            when {
                isFemaleSelected -> {
                    radioFemale.isChecked = false
                    isFemaleSelected = false
                }
                else -> {
                    radioFemale.isChecked = true
                    radioMale.isChecked = false
                    isFemaleSelected = true
                    isMaleSelected = false
                }
            }
        }
    }

    private fun setupBirthdayCalendar() {
        val toggleCalendar = View.OnClickListener {
            isCalendarOpen = !isCalendarOpen
            calendarCard.visibility = if (isCalendarOpen) View.VISIBLE else View.GONE
        }

        btnSelectDate.setOnClickListener(toggleCalendar)
        inputBirthday.setOnClickListener(toggleCalendar)

        dateCalendar.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%04d", dayOfMonth, month + 1, year)
            inputBirthday.setText(selectedDate)
            inputBirthday.setBackgroundColor(normalColor)
            calendarCard.visibility = View.GONE
            isCalendarOpen = false
        }
    }

    private fun setupCheckbox() {
        checkTerms.setOnCheckedChangeListener { _, isChecked ->
            val textColor = if (isChecked) Color.parseColor("#424242") else Color.RED
            checkTerms.setTextColor(textColor)
        }
    }

    private fun setupRegister() {
        btnRegister.setOnClickListener {
            checkAndValidateForm()
        }
    }

    private fun checkAndValidateForm() {
        var allFieldsValid = true

        // Reset tất cả về trạng thái ban đầu
        listOf(inputFirstName, inputLastName, inputBirthday, inputAddress, inputEmail).forEach {
            it.setBackgroundColor(normalColor)
        }
        checkTerms.setTextColor(Color.parseColor("#424242"))

        // Kiểm tra từng trường
        if (inputFirstName.text.isNullOrEmpty()) {
            inputFirstName.setBackgroundColor(errorColor)
            allFieldsValid = false
        }

        if (inputLastName.text.isNullOrEmpty()) {
            inputLastName.setBackgroundColor(errorColor)
            allFieldsValid = false
        }

        if (!isMaleSelected && !isFemaleSelected) {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show()
            allFieldsValid = false
        }

        if (inputBirthday.text.isNullOrEmpty()) {
            inputBirthday.setBackgroundColor(errorColor)
            allFieldsValid = false
        }

        if (inputAddress.text.isNullOrEmpty()) {
            inputAddress.setBackgroundColor(errorColor)
            allFieldsValid = false
        }

        if (inputEmail.text.isNullOrEmpty()) {
            inputEmail.setBackgroundColor(errorColor)
            allFieldsValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(inputEmail.text.toString()).matches()) {
            inputEmail.setBackgroundColor(errorColor)
            Toast.makeText(this, "Invalid email format", Toast.LENGTH_SHORT).show()
            allFieldsValid = false
        }

        if (!checkTerms.isChecked) {
            checkTerms.setTextColor(Color.RED)
            allFieldsValid = false
        }

        // Thông báo kết quả
        if (allFieldsValid) {
            Toast.makeText(this, "Register successfully!", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "Please fill all required fields!", Toast.LENGTH_SHORT).show()
        }
    }
}