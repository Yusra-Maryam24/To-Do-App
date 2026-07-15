package com.example.todoapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.todoapp.ui.theme.TODOAPPTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dbHelper = DatabaseHelper(this)
        enableEdgeToEdge()
        setContent {
            TODOAPPTheme {
                var currentUserId by remember { mutableStateOf(-1) }
                var showSignUp by remember { mutableStateOf(false) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        if (currentUserId == -1) {
                            if (showSignUp) {
                                SignUpScreen(
                                    onSignUp = { username, password ->
                                    if (username.isNotBlank() && password.isNotBlank()) {
                                        val result = dbHelper.addUser(username, password)
                                        if (result != -1L) {
                                            Toast.makeText(this@MainActivity, "User Registered", Toast.LENGTH_SHORT).show()
                                            showSignUp = false
                                        } else {
                                            Toast.makeText(this@MainActivity, "User already exists", Toast.LENGTH_SHORT).show()
                                        }
                                    } else {
                                        Toast.makeText(this@MainActivity, "Please enter all details", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                    onBackToLogin = { showSignUp = false }
                                )
                            } else {
                                LoginScreen(
                                    onLogin = { username, password ->
                                    val userId = dbHelper.checkUser(username, password)
                                    if (userId != -1) {
                                        currentUserId = userId
                                    } else {
                                        Toast.makeText(this@MainActivity, "Invalid Credentials", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                    onNavigateToSignUp = { showSignUp = true }
                                )
                            }
                        } else {
                            TodoScreen(
                                userId = currentUserId,
                                dbHelper = dbHelper,
                                onLogout = { currentUserId = -1 }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LoginScreen(onLogin: (String, String) -> Unit, onNavigateToSignUp: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Login", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        TextField(value = username, onValueChange = { username = it }, label = { Text("Username") })
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { onLogin(username, password) }) {
            Text("Login")
        }
        TextButton(onClick = onNavigateToSignUp) {
            Text("Don't have an account? Sign Up")
        }
    }
}

@Composable
fun SignUpScreen(onSignUp: (String, String) -> Unit, onBackToLogin: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Sign Up", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        TextField(value = username, onValueChange = { username = it }, label = { Text("Username") })
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { onSignUp(username, password) }) {
            Text("Sign Up")
        }
        TextButton(onClick = onBackToLogin) {
            Text("Already have an account? Login")
        }
    }
}

@Composable
fun TodoScreen(userId: Int, dbHelper: DatabaseHelper, onLogout: () -> Unit) {
    var tasks by remember { mutableStateOf(dbHelper.getTasks(userId)) }
    var newTaskTitle by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("My To-Dos", style = MaterialTheme.typography.headlineMedium)
            Button(onClick = onLogout) { Text("Logout") }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            TextField(
                value = newTaskTitle,
                onValueChange = { newTaskTitle = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Add a task") }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                if (newTaskTitle.isNotBlank()) {
                    dbHelper.addTask(userId, newTaskTitle)
                    tasks = dbHelper.getTasks(userId)
                    newTaskTitle = ""
                }
            }) {
                Text("Add")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn {
            items(tasks) { task ->
                TaskItem(
                    task = task,
                    onDelete = {
                        dbHelper.deleteTask(task.id)
                        tasks = dbHelper.getTasks(userId)
                    },
                    onToggleComplete = { isChecked ->
                        dbHelper.updateTaskStatus(task.id, isChecked)
                        tasks = dbHelper.getTasks(userId)
                    }
                )
            }
        }
    }
}

@Composable
fun TaskItem(task: Task, onDelete: () -> Unit, onToggleComplete: (Boolean) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = task.isCompleted, onCheckedChange = onToggleComplete)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = task.title,
                    style = if (task.isCompleted) {
                        MaterialTheme.typography.bodyLarge.copy(
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                        )
                    } else {
                        MaterialTheme.typography.bodyLarge
                    }
                )
            }
            IconButton(onClick = onDelete) {
                Text("X")
            }
        }
    }
}
