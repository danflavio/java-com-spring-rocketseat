package br.com.danielflavio.todolist.task;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ITaskRepository extends JpaRepository<TaskModel, UUID> {
    
    List<TaskModel> findByIdUser(UUID idUser);
    List<TaskModel> findByIdUserAndStatus(UUID idUser, String status);

}