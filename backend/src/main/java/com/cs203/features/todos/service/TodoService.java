package com.cs203.features.todos.service;

import com.cs203.features.todos.dto.CreateTodoRequest;
import com.cs203.features.todos.dto.TodoResponse;
import com.cs203.features.todos.Todo;
import com.cs203.features.todos.TodoRepository;
import com.cs203.features.users.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TodoService {
    
    private final TodoRepository todoRepository;
    
    @Autowired
    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }
    
    public TodoResponse createTodo(CreateTodoRequest request, User user) {
        Todo todo = new Todo();
        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        todo.setUser(user);
        todo.setCompleted(false);
        
        Todo savedTodo = todoRepository.save(todo);
        return convertToResponse(savedTodo);
    }
    
    public List<TodoResponse> getUserTodos(User user) {
        List<Todo> todos = todoRepository.findByUserOrderByCreatedAtDesc(user);
        return todos.stream()
                   .map(this::convertToResponse)
                   .collect(Collectors.toList());
    }
    
    public List<TodoResponse> getUserTodosByStatus(User user, Boolean completed) {
        List<Todo> todos = todoRepository.findByUserAndCompletedOrderByCreatedAtDesc(user, completed);
        return todos.stream()
                   .map(this::convertToResponse)
                   .collect(Collectors.toList());
    }
    
    public TodoResponse toggleTodoCompletion(Long todoId, User user) {
        Todo todo = todoRepository.findByIdAndUser(todoId, user)
                .orElseThrow(() -> new RuntimeException("Todo not found or access denied"));
        
        todo.setCompleted(!todo.getCompleted());
        Todo savedTodo = todoRepository.save(todo);
        return convertToResponse(savedTodo);
    }
    
    public void deleteTodo(Long todoId, User user) {
        Todo todo = todoRepository.findByIdAndUser(todoId, user)
                .orElseThrow(() -> new RuntimeException("Todo not found or access denied"));
        
        todoRepository.delete(todo);
    }
    
    private TodoResponse convertToResponse(Todo todo) {
        return new TodoResponse(
            todo.getId(),
            todo.getTitle(),
            todo.getDescription(),
            todo.getCompleted(),
            todo.getCreatedAt(),
            todo.getUpdatedAt(),
            todo.getUser().getUsername()
        );
    }
}
