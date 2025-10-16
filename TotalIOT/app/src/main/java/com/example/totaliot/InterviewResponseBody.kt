package com.example.app.model


// API 응답 데이터 모델
// GPT API로부터 받는 응답의 구조를 정의
data class InterviewResponseBody(
    val id: String,                // 응답 식별자
    val created: Long,             // 생성 시간 타임스탬프
    val model: String,             // 사용된 모델 정보
    val choices: List<Choice>,     // 생성된 응답 목록
) {
    // 응답 선택지 정보
    data class Choice(
        val index: Int,            // 선택지 인덱스
        val message: Message,      // 응답 메시지
        val logprobs: String?,     // 로그 확률값 (nullable)
        val finish_reason: String  // 응답 종료 이유
    )

    // 응답 메시지 구조
    data class Message(
        val role: String,         // 메시지 작성자 역할
        val content: String,      // 메시지 내용
        val refusal: String?      // 거절 사유 (nullable)
    )
}