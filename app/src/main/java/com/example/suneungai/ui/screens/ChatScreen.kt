package com.example.suneungai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.suneungai.api.GeminiChatViewModel
import com.example.suneungai.data.Message
import com.example.suneungai.data.subjects
import com.example.suneungai.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    subjectId: String,
    onBackClick: () -> Unit
) {
    val subject = subjects.find { it.id == subjectId }
    val viewModel = remember { GeminiChatViewModel() }
    var messages by remember { mutableStateOf(listOf<Message>()) }
    var inputText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    
    // Initial greeting message
    LaunchedEffect(Unit) {
        if (messages.isEmpty()) {
            messages = listOf(
                Message(
                    text = "안녕하세요! ${subject?.name} AI 선생님입니다. 궁금한 점이 있으면 편하게 질문해주세요! 😊",
                    isUser = false
                )
            )
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = subject?.color?.copy(alpha = 0.15f) ?: Color.Gray
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = subject?.emoji ?: "📚",
                                    fontSize = 20.sp
                                )
                            }
                        }
                        Column {
                            Text(
                                text = subject?.name ?: "과목",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "AI 선생님",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "뒤로가기"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* More options */ }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "더보기"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        bottomBar = {
            ChatInputBar(
                inputText = inputText,
                onInputChange = { inputText = it },
                onSendClick = {
                    if (inputText.isNotBlank() && !isLoading) {
                        // Add user message
                        messages = messages + Message(text = inputText, isUser = true)
                        val userQuestion = inputText
                        inputText = ""
                        isLoading = true
                        
                        // Scroll to bottom
                        coroutineScope.launch {
                            listState.animateScrollToItem(messages.size)
                        }
                        
                        // Call Gemini API
                        coroutineScope.launch {
                            try {
                                android.util.Log.d("ChatScreen", "Sending message: $userQuestion")
                                val aiResponse = viewModel.sendMessage(userQuestion, subject?.name ?: "")
                                android.util.Log.d("ChatScreen", "Received response: $aiResponse")
                                messages = messages + Message(text = aiResponse, isUser = false)
                                listState.animateScrollToItem(messages.size)
                            } catch (e: Exception) {
                                android.util.Log.e("ChatScreen", "Error occurred", e)
                                val errorMessage = when {
                                    e.message?.contains("Unable to resolve host") == true -> 
                                        "인터넷 연결을 확인해주세요."
                                    e.message?.contains("401") == true -> 
                                        "API 키가 유효하지 않습니다. local.properties를 확인해주세요."
                                    e.message?.contains("429") == true -> 
                                        "요청이 너무 많습니다. 잠시 후 다시 시도해주세요."
                                    e.message?.contains("timeout") == true -> 
                                        "응답 시간이 초과되었습니다. 다시 시도해주세요."
                                    else -> 
                                        "오류: ${e.message ?: "알 수 없는 오류"}\n\n네트워크 연결을 확인해주세요."
                                }
                                messages = messages + Message(
                                    text = errorMessage,
                                    isUser = false
                                )
                            } finally {
                                isLoading = false
                            }
                        }
                    }
                },
                subjectColor = subject?.color ?: Color.Gray,
                isLoading = isLoading
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(paddingValues)
        ) {
            if (messages.isEmpty()) {
                // Empty state
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = subject?.emoji ?: "📚",
                        fontSize = 64.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "${subject?.name} 공부를 시작해볼까요?",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "궁금한 점을 자유롭게 질문해주세요",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(messages) { message ->
                        MessageBubble(
                            message = message,
                            subjectColor = subject?.color ?: Color.Gray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MessageBubble(
    message: Message,
    subjectColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!message.isUser) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = subjectColor.copy(alpha = 0.15f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SmartToy,
                        contentDescription = null,
                        tint = subjectColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
        
        Surface(
            shape = RoundedCornerShape(
                topStart = if (message.isUser) 16.dp else 4.dp,
                topEnd = if (message.isUser) 4.dp else 16.dp,
                bottomStart = 16.dp,
                bottomEnd = 16.dp
            ),
            color = if (message.isUser) subjectColor else ChatBubbleAI,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text(
                text = message.text,
                modifier = Modifier.padding(12.dp, 10.dp),
                fontSize = 15.sp,
                color = if (message.isUser) Color.White else TextPrimary,
                lineHeight = 20.sp
            )
        }
        
        if (message.isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = subjectColor.copy(alpha = 0.15f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = subjectColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatInputBar(
    inputText: String,
    onInputChange: (String) -> Unit,
    onSendClick: () -> Unit,
    subjectColor: Color,
    isLoading: Boolean = false
) {
    Surface(
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Input field
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                color = BackgroundLight
            ) {
                TextField(
                    value = inputText,
                    onValueChange = onInputChange,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                    placeholder = {
                        Text(
                            text = if (isLoading) "AI가 생각하는 중..." else "질문을 입력하세요...",
                            color = TextSecondary
                        )
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = BackgroundLight,
                        unfocusedContainerColor = BackgroundLight,
                        disabledContainerColor = BackgroundLight,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    maxLines = 4
                )
            }
            
            // Send button or loading indicator
            if (isLoading) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = subjectColor.copy(alpha = 0.3f),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = subjectColor,
                            strokeWidth = 3.dp
                        )
                    }
                }
            } else {
                Surface(
                    onClick = onSendClick,
                    shape = RoundedCornerShape(24.dp),
                    color = if (inputText.isNotBlank()) subjectColor else Color.Gray.copy(alpha = 0.3f),
                    modifier = Modifier.size(48.dp)
                ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "전송",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                }
            }
        }
    }
}
