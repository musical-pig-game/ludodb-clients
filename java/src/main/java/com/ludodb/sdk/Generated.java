package com.ludodb.sdk;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/** Marks a method whose remaining branch is impossible on a normal JVM. JaCoCo ignores it. */
@Retention(RetentionPolicy.CLASS)
public @interface Generated {}
