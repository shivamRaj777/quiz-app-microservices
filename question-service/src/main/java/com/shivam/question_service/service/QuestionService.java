package com.shivam.question_service.service;

import com.shivam.question_service.dao.QuestionDao;
import com.shivam.question_service.dto.Response;
import com.shivam.question_service.entity.Question;
import com.shivam.question_service.entity.QuestionWrapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class QuestionService {

    private final QuestionDao questionDao;
    QuestionService(QuestionDao questionDao) {
        this.questionDao = questionDao;
    }

    public List<Question> getAllQuestions() {
        return questionDao.findAll();
    }

    public Question addQuestion(Question question){
        return questionDao.save(question);
    }

    public List<Question> getQuestionsByCategory(String category){
        return questionDao.findByCategory(category);
    }

    public void deleteQuestionById(Integer id){
        Question question = questionDao.findById(id).get();
        questionDao.delete(question);
    }

    public Question updateQuestionById(Integer id, Question request) {
        // 1. Check if question exists
        Question existing = questionDao.findById(id)
                .orElseThrow(() -> new RuntimeException("Question with id " + id + " not found"));

        // 2. Update only the fields that are sent (not null) in Postman
        Question updatedQuestion = Question.builder()
                .category(request.getCategory() != null ? request.getCategory() : existing.getCategory())
                .questionTitle(request.getQuestionTitle() != null ? request.getQuestionTitle() : existing.getQuestionTitle())
                .difficultyLevel(request.getDifficultyLevel() != null ? request.getDifficultyLevel() : existing.getDifficultyLevel())
                .option1(request.getOption1() != null ? request.getOption1() : existing.getOption1())
                .option2(request.getOption2() != null ? request.getOption2() : existing.getOption2())
                .option3(request.getOption3() != null ? request.getOption3() : existing.getOption3())
                .option4(request.getOption4() != null ? request.getOption4() : existing.getOption4())
                .rightAnswer(request.getRightAnswer() != null ? request.getRightAnswer() : existing.getRightAnswer())
                .build();

        // 3. Save and return
        return questionDao.save(updatedQuestion);
    }

    public ResponseEntity<List<Integer>> getQuestionForQuiz(String category, Integer numQuestions) {
        List<Integer> questions = questionDao.findRandomQuestionsByCategory(category, numQuestions);
        return new ResponseEntity<>(questions, HttpStatus.OK);
    }

    public ResponseEntity<List<QuestionWrapper>> getQuestionFromIds(List<Integer> questionIds) {
        List<QuestionWrapper> wrappers=new ArrayList<>(); //this is used for storing only relevant information from question id
        List<Question> questions = new ArrayList<>();//this is used for storing question obj in respective index bsed on question ids
        //fetched all those questions based on those ids
        for(Integer questionId : questionIds){
            Question question = questionDao.findById(questionId).get();
            questions.add(question);
        }
        //convert question into question wrapper obj
        for(Question question : questions){
            QuestionWrapper wrapper = new QuestionWrapper();
            wrapper.setId(question.getId());
            wrapper.setQuestionTitle(question.getQuestionTitle());
            wrapper.setOption1(question.getOption1());
            wrapper.setOption2(question.getOption2());
            wrapper.setOption3(question.getOption3());
            wrapper.setOption4(question.getOption4());
            wrappers.add(wrapper);
        }
        return new ResponseEntity<>(wrappers, HttpStatus.OK);
    }

    public ResponseEntity<Integer> getScore(List<Response> responses) {
        int right = 0;
        for(Response response : responses){
            Question question = questionDao.findById(response.getId()).get();
            if(response.getResponse().equals(question.getRightAnswer())){
                right++;
            }
        }
        return new ResponseEntity<>(right, HttpStatus.OK);
    }
}
