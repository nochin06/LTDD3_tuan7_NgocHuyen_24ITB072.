package com.example.tuan7

import android.content.Intent // Import thêm cái này
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.tuan7.ui.theme.Tuan7Theme
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Tuan7Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FirebaseUI()
                }
            }
        }
    }
}

@Composable
fun FirebaseUI() {
    val context = LocalContext.current
    val courseName = remember { mutableStateOf("") }
    val courseDuration = remember { mutableStateOf("") }
    val courseDescription = remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Thêm dữ liệu vào Firebase", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(20.dp))

        // Các ô nhập liệu giữ nguyên
        OutlinedTextField(
            value = courseName.value,
            onValueChange = { courseName.value = it },
            label = { Text("Tên khóa học") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = courseDuration.value,
            onValueChange = { courseDuration.value = it },
            label = { Text("Thời lượng") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = courseDescription.value,
            onValueChange = { courseDescription.value = it },
            label = { Text("Mô tả") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Nút Lưu khóa học (Thêm dữ liệu)
        Button(
            onClick = {
                if (courseName.value.isEmpty() || courseDuration.value.isEmpty() || courseDescription.value.isEmpty()) {
                    Toast.makeText(context, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                } else {
                    addDataToFirebase(courseName.value, courseDuration.value, courseDescription.value, context)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Lưu khóa học")
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- NÚT XEM DANH SÁCH MỚI THÊM Ở ĐÂY ---
        OutlinedButton(
            onClick = {
                // Lệnh chuyển sang màn hình danh sách
                val intent = Intent(context, CourseDetailsActivity::class.java)
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Xem danh sách khóa học")
        }
    }
}

// Hàm addDataToFirebase giữ nguyên như cũ
fun addDataToFirebase(name: String, duration: String, description: String, context: android.content.Context) {
    val db = FirebaseFirestore.getInstance()
    val dbCourses = db.collection("Courses")
    val id = dbCourses.document().id
    val course = Course(id, name, duration, description)

    dbCourses.document(id).set(course)
        .addOnSuccessListener {
            Toast.makeText(context, "Thêm thành công!", Toast.LENGTH_SHORT).show()
        }
        .addOnFailureListener {
            Toast.makeText(context, "Lỗi khi thêm dữ liệu", Toast.LENGTH_SHORT).show()
        }
}