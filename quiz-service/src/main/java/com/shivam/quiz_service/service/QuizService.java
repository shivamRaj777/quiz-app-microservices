package com.shivam.quiz_service.service;

import com.shivam.quiz_service.dao.QuizDao;
import com.shivam.quiz_service.dto.Response;
import com.shivam.quiz_service.entity.QuestionWrapper;
import com.shivam.quiz_service.entity.Quiz;
import com.shivam.quiz_service.feignhelper.QuizInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class QuizService {
    private final QuizDao quizDao;

    QuizService (QuizDao quizDao) {
        this.quizDao = quizDao;
    }
    @Autowired
    QuizInterface quizInterface;

    public ResponseEntity<String> createQuiz(String category,Integer numQ,String title) {
       List<Integer>questions = quizInterface.getQuestionsForQuiz(category,numQ).getBody();
       Quiz quiz = new Quiz();
       quiz.setTitle(title);
       quiz.setQuestionIds(questions);
       quizDao.save(quiz);
       return new ResponseEntity<>("Success",HttpStatus.CREATED);
    }
    //here id is basically when we create quiz everytime with different category 0r same with different nu of questions
    //we have id for it and thats quiz id->so for this id we need the question from question service but we want only questionwrapper.
    public ResponseEntity<List<QuestionWrapper>> getQuizQuestions(Integer id) {
        Quiz quiz = quizDao.findById(id).get(); //get the quiz by their id
        //for this quiz id we have questions associated with their id's
        List<Integer>questionIds = quiz.getQuestionIds();
        //calling the other service for the questions from question service
        ResponseEntity<List<QuestionWrapper>> questions=quizInterface.getQuestionsFromId(questionIds);
        return questions;
    }

    public ResponseEntity<Integer> calculateResult(Integer id, List<Response> responses) {
        //just call the question service for calculating the result;
        ResponseEntity<Integer>score=quizInterface.getScore(responses);
        return score;
    }
}
