package com.example.tuan7 // Đổi lại đúng package của bạn

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tuan7.ui.theme.Tuan7Theme
import com.google.firebase.firestore.FirebaseFirestore

// Định nghĩa màu xanh chủ đạo
val updateGreenColor = Color(0xFF0F9D58)

class UpdateCourse : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Tuan7Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                backgroundColor = updateGreenColor,
                                title = {
                                    Text(
                                        text = "Cập Nhật Khóa Học",
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center,
                                        color = Color.White
                                    )
                                }
                            )
                        }
                    ) { innerPadding ->
                        // Lấy dữ liệu được truyền từ Intent của màn hình danh sách
                        val name = intent.getStringExtra("courseName")
                        val duration = intent.getStringExtra("courseDuration")
                        val description = intent.getStringExtra("courseDescription")
                        val id = intent.getStringExtra("courseID")

                        Column(modifier = Modifier.padding(innerPadding)) {
                            FirebaseUI(LocalContext.current, name, duration, description, id)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FirebaseUI(
    context: Context,
    name: String?,
    duration: String?,
    description: String?,
    courseID: String?
) {
    // Khởi tạo các trạng thái với giá trị ban đầu là dữ liệu cũ nhận được
    val courseName = remember { mutableStateOf(name ?: "") }
    val courseDuration = remember { mutableStateOf(duration ?: "") }
    val courseDescription = remember { mutableStateOf(description ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Ô nhập tên khóa học (đã có dữ liệu cũ)
        TextField(
            value = courseName.value,
            onValueChange = { courseName.value = it },
            placeholder = { Text(text = "Nhập tên khóa học") },
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Color.Black, fontSize = 15.sp),
            singleLine = true,
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Ô nhập thời lượng
        TextField(
            value = courseDuration.value,
            onValueChange = { courseDuration.value = it },
            placeholder = { Text(text = "Nhập thời lượng") },
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Color.Black, fontSize = 15.sp),
            singleLine = true,
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Ô nhập mô tả
        TextField(
            value = courseDescription.value,
            onValueChange = { courseDescription.value = it },
            placeholder = { Text(text = "Nhập mô tả") },
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Color.Black, fontSize = 15.sp),
            singleLine = true,
        )
        Spacer(modifier = Modifier.height(20.dp))

        // Nút bấm để thực hiện cập nhật
        Button(
            onClick = {
                // Kiểm tra xem người dùng có để trống ô nào không
                if (TextUtils.isEmpty(courseName.value)) {
                    Toast.makeText(context, "Vui lòng nhập tên", Toast.LENGTH_SHORT).show()
                } else if (TextUtils.isEmpty(courseDuration.value)) {
                    Toast.makeText(context, "Vui lòng nhập thời lượng", Toast.LENGTH_SHORT).show()
                } else if (TextUtils.isEmpty(courseDescription.value)) {
                    Toast.makeText(context, "Vui lòng nhập mô tả", Toast.LENGTH_SHORT).show()
                } else {
                    // Gọi hàm cập nhật dữ liệu lên Firebase
                    updateDataToFirebase(
                        courseID,
                        courseName.value,
                        courseDuration.value,
                        courseDescription.value,
                        context
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Cập Nhật Dữ Liệu", modifier = Modifier.padding(8.dp))
        }
    }
}

private fun updateDataToFirebase(
    courseID: String?,
    name: String?,
    duration: String?,
    description: String?,
    context: Context
) {
    // Tạo đối tượng Course mới với thông tin đã sửa
    val updatedCourse = Course(courseID, name, duration, description)

    val db = FirebaseFirestore.getInstance()

    // Tìm đúng Document theo ID và ghi đè dữ liệu mới (set)
    db.collection("Courses").document(courseID.toString()).set(updatedCourse)
        .addOnSuccessListener {
            Toast.makeText(context, "Cập nhật thành công!", Toast.LENGTH_SHORT).show()

            // Sau khi cập nhật xong, quay về màn hình danh sách
            val i = Intent(context, CourseDetailsActivity::class.java)
            context.startActivity(i)
        }
        .addOnFailureListener { e ->
            Toast.makeText(context, "Lỗi cập nhật: " + e.message, Toast.LENGTH_SHORT).show()
        }
}