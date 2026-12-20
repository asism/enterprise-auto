package com.example.framework.models;

/** Typed representation of the JSONPlaceholder post response. */
public record PostResponse(int userId, int id, String title, String body) {}
