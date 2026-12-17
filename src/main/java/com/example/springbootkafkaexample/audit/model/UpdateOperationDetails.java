package com.example.springbootkafkaexample.audit.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonPropertyOrder({"fieldName", "changedFrom", "changedTo"})
public class UpdateOperationDetails {
    private String fieldName;
    private String changedFrom;
    private String changedTo;
}
