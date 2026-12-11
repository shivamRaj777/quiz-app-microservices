package com.shivam.quiz_service.dto;

import lombok.Data;

@Data
public class QuizDto {
    String category;
    Integer numQ;
    String title;
}
