package com.school.studentrecord

import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues
import android.graphics.Typeface
import android.view.ViewGroup
import android.widget.*

class StudentDb(context: Context) : SQLiteOpenHelper(context, "students.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE students(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, father TEXT, mobile TEXT, class_name TEXT, roll TEXT, address TEXT, caste TEXT, domicile TEXT, income TEXT)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
    fun add(values: ContentValues) { writableDatabase.insert("students", null, values) }
    fun all(): List<String> {
        val result = mutableListOf<String>()
        readableDatabase.rawQuery("SELECT id,name,father,class_name,roll FROM students ORDER BY id DESC", null).use { c ->
            while (c.moveToNext()) result.add("${c.getInt(0)}. ${c.getString(1)} | पिता: ${c.getString(2)} | कक्षा: ${c.getString(3)} | रोल: ${c.getString(4)}")
        }
        return result
    }
}

class MainActivity : Activity() {
    private lateinit var db: StudentDb
    private val fields = linkedMapOf<String, EditText>()
    private lateinit var list: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = StudentDb(this)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 24, 24, 24) }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val title = TextView(this).apply { text = "Govt. H.S. School Edka\nStudent Record Manager"; textSize = 23f; setTypeface(null, Typeface.BOLD); setPadding(0,0,0,20) }
        content.addView(title)
        val labels = listOf("विद्यार्थी का नाम" to "name", "पिता का नाम" to "father", "मोबाइल नंबर" to "mobile", "कक्षा" to "class_name", "रोल नंबर" to "roll", "पता" to "address", "जाति" to "caste", "मूल निवासी / Domicile" to "domicile", "आय विवरण" to "income")
        labels.forEach { (label, key) ->
            content.addView(TextView(this).apply { text = label; textSize = 15f })
            val input = EditText(this).apply { hint = label; textSize = 16f }
            fields[key] = input
            content.addView(input, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }
        val save = Button(this).apply { text = "विद्यार्थी सेव करें"; setOnClickListener { saveStudent() } }
        content.addView(save)
        content.addView(TextView(this).apply { text = "सेव किए गए विद्यार्थी"; textSize = 19f; setTypeface(null, Typeface.BOLD); setPadding(0,24,0,8) })
        list = TextView(this).apply { textSize = 14f }
        content.addView(list)
        content.addView(TextView(this).apply { text = "प्रारंभिक संस्करण: डेटा इसी फोन में सेव होता है। इसमें अभी Admin/Operator लॉगिन, क्लाउड बैकअप, दस्तावेज़ अपलोड, Aadhaar/बैंक एन्क्रिप्शन और PDF/ZIP निर्यात शामिल नहीं हैं। इन सुविधाओं और सुरक्षा की पुष्टि होने तक वास्तविक Aadhaar/बैंक जानकारी दर्ज न करें।"; textSize = 12f; setPadding(0,24,0,12) })
        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
        refresh()
    }
    private fun saveStudent() {
        val name = fields["name"]?.text.toString().trim()
        if (name.isEmpty()) { Toast.makeText(this, "विद्यार्थी का नाम भरें", Toast.LENGTH_SHORT).show(); return }
        val values = ContentValues()
        fields.forEach { (key, edit) -> values.put(key, edit.text.toString().trim()) }
        db.add(values)
        fields.values.forEach { it.text.clear() }
        Toast.makeText(this, "रिकॉर्ड सेव हो गया", Toast.LENGTH_SHORT).show()
        refresh()
    }
    private fun refresh() { list.text = db.all().joinToString("\n\n").ifEmpty { "अभी कोई रिकॉर्ड नहीं है।" } }
}
