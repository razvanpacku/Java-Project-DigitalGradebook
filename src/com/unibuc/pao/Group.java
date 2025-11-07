package com.unibuc.pao;

import java.util.Arrays;
import java.util.Vector;

public class Group implements HasPrimaryKey {
    private final int id;

    private final int year;
    private final int group;

    public Group(int id, int year, int group) {
        this.id = id;
        this.year = year;
        this.group = group;
    }

    public Group(int id, int number){
        this.id = id;
        int number1= number, c = 0;
        while(number1 > 0){
            c++;
            number1/=10;
        }
        if(c == 3){
            this.year = number/100;
            this.group = number%100;
        }
        else{
            throw new IllegalArgumentException("Invalid group number.");
        }
    }

    @Override
    public int getId(){
        return id;
    }

    public int getYear() {
        return year;
    }
    public int getGroup() {
        return group;
    }

    @Override
    public String toString() {
        return String.valueOf(year) + String.valueOf(group);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((Group) o).id;
    }
}
