package com.example.mini.moodle.aws.materials.models;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

/** Represents the different types of materials. */
@Getter
@RequiredArgsConstructor
@ToString
public enum MaterialType {
  TEXT,
  IMAGE
}
