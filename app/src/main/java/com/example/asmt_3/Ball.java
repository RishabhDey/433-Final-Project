package com.example.asmt_3;

public class Ball{
    float curr_x, curr_y;
    float velocity  = 0F;
    float gravity = 9.81F;
    float bounce = 0.7F;
    boolean isActive = true;

    Ball(float x, float y){
        this.curr_x = x;
        this.curr_y = y;

    }

    void animate(float time, int height){
        if(!isActive) return;

        velocity += time * gravity * 100;
        curr_y += velocity * time;

        if(curr_y >= height - 10){
            curr_y = height - 10;
            velocity = -Math.abs(velocity) * bounce;
            if (Math.abs(velocity) < 50){
                isActive = false;
            }

        }

    }

}
