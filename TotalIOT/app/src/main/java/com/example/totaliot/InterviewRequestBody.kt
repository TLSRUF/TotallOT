package com.example.app.model

// API 요청에 사용될 데이터 모델
// model: GPT 모델 식별자
// messages: 시스템, 어시스턴트, 사용자 간의 대화 내용
data class InterviewRequestBody(
    val model: String,
    val messages: List<Message>
) {
    data class Message(
        val role: String,    // system, assistant, user 중 하나
        val content: String  // 실제 메시지 내용
    )
}