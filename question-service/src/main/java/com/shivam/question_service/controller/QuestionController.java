package com.shivam.question_service.controller;

import com.shivam.question_service.dto.Response;
import com.shivam.question_service.entity.Question;
import com.shivam.question_service.entity.QuestionWrapper;
import com.shivam.question_service.service.QuestionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("question")
public class QuestionController {

    private final QuestionService questionService;
    QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping("/allQuestions")
    public List<Question> allQuestions(){
        return questionService.getAllQuestions();
    }

    @PostMapping("/addQuestion")
    public ResponseEntity<Question> addQuestion(@RequestBody Question question){
        Question questio= questionService.addQuestion(question);
        return new ResponseEntity<>(questio, HttpStatus.CREATED);
    }

    @GetMapping("/{category}")
    public List<Question> allQuestionsByCategory(@PathVariable String category){
        return questionService.getQuestionsByCategory(category);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteQuestionById(@PathVariable Integer id){
        questionService.deleteQuestionById(id);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Question> updateQuestionById(@PathVariable Integer id, @RequestBody Question question){
        Question questio= questionService.updateQuestionById(id, question);
        return new ResponseEntity<>(questio, HttpStatus.OK);
    }

    @GetMapping("/generate")
    public ResponseEntity<List<Integer>> getQuestionsForQuiz(@RequestParam String category, @RequestParam Integer numQuestions){
        return questionService.getQuestionForQuiz(category,numQuestions);
    }

    @PostMapping("/getQuestions")
    public ResponseEntity<List<QuestionWrapper>> getQuestionsFromId(@RequestBody List<Integer> questionIds){
        return questionService.getQuestionFromIds(questionIds);
    }

    @PostMapping("/getScore")
    public ResponseEntity<Integer> getScore(@RequestBody List<Response> responses){
        return questionService.getScore(responses);
    }
}
