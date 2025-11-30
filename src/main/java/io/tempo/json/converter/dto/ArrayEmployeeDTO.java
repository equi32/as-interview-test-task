package io.tempo.json.converter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ArrayEmployeeDTO {
    @JsonProperty("user_id")
    public long userId;

    @JsonProperty("first_name")
    public String firstName;

    @JsonProperty("last_name")
    public String lastName;

    @JsonProperty("contact_email")
    public String email;

    @JsonProperty("job_title")
    public String jobTitle;

    @JsonProperty("is_active")
    public int isActive;
}
