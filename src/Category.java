package com.todo;


public class Category {
private String name;


public Category(String name) {
this.name = name == null ? "General" : name.trim();
}


public String getName() {
return name;
}


public void setName(String name) {
this.name = name == null ? "General" : name.trim();
}


@Override
public String toString() {
return name;
}
}