package mate.academy.taskmanagement.controller;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import mate.academy.taskmanagement.dto.CommentRequestDto;
import mate.academy.taskmanagement.dto.CommentResponseDto;
import mate.academy.taskmanagement.service.CommentService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {
    private final CommentService commentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponseDto create(Authentication authentication,
                                     @RequestBody @Valid CommentRequestDto requestDto) {
        return commentService.create(authentication.getName(), requestDto);
    }

    @GetMapping
    public List<CommentResponseDto> getByTask(Authentication authentication,
                                              @RequestParam Long taskId) {
        return commentService.getByTask(authentication.getName(), taskId);
    }
}
