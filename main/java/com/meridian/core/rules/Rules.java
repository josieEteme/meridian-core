package com.meridian.rules;
import java.util.Optional;
import java.util.List;

public interface Rules {
    Optional<String> validateRecord(List<String> record);
}