package com.example.tuan7

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tuan7.ui.theme.Tuan7Theme
import com.google.firebase.firestore.FirebaseFirestore

class CourseDetailsActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Tuan7Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Danh sách lưu trữ khóa học lấy từ Firebase
                    val courseList = remember { mutableStateListOf<Course?>() }
                    val db: FirebaseFirestore = FirebaseFirestore.getInstance()

                    // Gọi dữ liệu từ Firestore
                    db.collection("Courses").get()
                        .addOnSuccessListener { queryDocumentSnapshots ->
                            if (!queryDocumentSnapshots.isEmpty) {
                                val list = queryDocumentSnapshots.documents
                                courseList.clear() // Xóa danh sách cũ trước khi nạp mới để tránh trùng lặp
                                for (d in list) {
                                    val c: Course? = d.toObject(Course::class.java)
                                    if (c != null) {
                                        c.courseID = d.id // Quan trọng: lấy ID để sau này sửa/xóa
                                        courseList.add(c)
                                    }
                                }
                            } else {
                                Toast.makeText(this, "Không tìm thấy dữ liệu", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Lỗi khi lấy dữ liệu từ Firebase", Toast.LENGTH_SHORT).show()
                        }

                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = "Danh Sách Khóa Học",
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            )
                        }
                    ) { innerPadding ->
                        Column(modifier = Modifier.padding(innerPadding)) {
                            FirebaseUI(LocalContext.current, courseList)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun FirebaseUI(context: Context, courseList: SnapshotStateList<Course?>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5)), // Đổi màu nền xám nhẹ cho chuyên nghiệp
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(10.dp)
        ) {
            itemsIndexed(courseList) { index, item ->
                Card(
                    // --- ĐÃ MỞ INTENT ĐỂ CHUYỂN SANG TRANG UPDATE ---
                    onClick = {
                        val i = Intent(context, UpdateCourse::class.java)
                        i.putExtra("courseName", item?.courseName)
                        i.putExtra("courseDuration", item?.courseDuration)
                        i.putExtra("courseDescription", item?.courseDescription)
                        i.putExtra("courseID", item?.courseID)
                        context.startActivity(i)
                    },
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxWidth(),
                    elevation = 4.dp,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                    ) {
                        Text(
                            text = item?.courseName ?: "N/A",
                            color = Color(0xFF0F9D58), // Màu xanh GFG
                            style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Thời lượng: ${item?.courseDuration}",
                            style = TextStyle(fontSize = 15.sp, color = Color.Black)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = item?.courseDescription ?: "",
                            style = TextStyle(fontSize = 14.sp, color = Color.Gray)
                        )
                    }
                }
            }
        }
    }
}