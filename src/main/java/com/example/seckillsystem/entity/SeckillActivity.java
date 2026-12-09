package com.example.seckillsystem.entity;

import java.time.LocalDateTime;

public class SeckillActivity {
    private Long id;
    private String title;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
    private Integer actualStatus;
    private LocalDateTime createdAt;

    public SeckillActivity(){
    }

    public SeckillActivity(Long id, String title, LocalDateTime startTime, LocalDateTime endTime, Integer status, LocalDateTime createdAt){
        this.id = id;
        this.title = title;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.actualStatus = actualStatus;
        this.createdAt = createdAt;
    }

    public Long getId(){
        return id;
    }
    public void setId(Long id){
        this.id = id;
    }
    public String getTitle(){
        return title;
    }
    public void setTitle(String title){
        this.title = title;
    }
    public LocalDateTime getStartTime(){
        return startTime;
    }
    public void setStartTime(LocalDateTime startTime){
        this.startTime = startTime;
    }
    public LocalDateTime getEndTime(){
        return endTime;
    }
    public void setEndTime(LocalDateTime endTime){
        this.endTime = endTime;
    }
    public Integer getStatus(){
        return status;
    }
    public void setStatus(Integer status){
        this.status = status;
    }
    public Integer getActualStatus(){
        return actualStatus;
    }
    public void setActualStatus(Integer actualStatus){
        this.actualStatus = actualStatus;
    }
    public LocalDateTime getCreatedAt(){
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt){
        this.createdAt = createdAt;
    }
}
