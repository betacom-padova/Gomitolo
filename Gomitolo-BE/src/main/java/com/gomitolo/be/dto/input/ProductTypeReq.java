package com.gomitolo.be.dto.input;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@SuperBuilder
@JsonPropertyOrder({"id", "description"})
public class ProductTypeReq {

    @NotNull(groups = ValidationGroup.Update.class, message = "type-no-id")
    private Integer id;

    @NotBlank(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "type-no-description")
    private String description;

}