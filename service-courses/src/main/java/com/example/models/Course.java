package com.example.models;

import jakarta.persistence.*;


@Entity
@Table(name = "courses")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "name")
    private String name;

    @Column(name = "description")
    private String description;

    // Constructors, getters, and setters

    public Course(int id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public Course() {

    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

//package com.example.models;
//
//import java.util.Objects;
//import com.fasterxml.jackson.annotation.JsonProperty;
//import com.fasterxml.jackson.annotation.JsonCreator;
//import io.swagger.v3.oas.annotations.media.Schema;
//import java.util.UUID;
//import org.threeten.bp.OffsetDateTime;
//import org.springframework.validation.annotation.Validated;
//import org.openapitools.jackson.nullable.JsonNullable;
//import com.swagger.configuration.NotUndefined;
//import com.fasterxml.jackson.annotation.JsonInclude;
//import com.fasterxml.jackson.annotation.JsonSetter;
//import com.fasterxml.jackson.annotation.Nulls;
//import javax.validation.Valid;
//import javax.validation.constraints.*;
//
///**
// * Course
// */
//@Validated
//@NotUndefined
//@javax.annotation.Generated(value = "io.swagger.codegen.v3.generators.java.SpringCodegen", date = "2025-03-20T12:39:37.884330605Z[GMT]")
//
//
//public class Course   {
//    @JsonProperty("id")
//
//    @JsonInclude(JsonInclude.Include.NON_ABSENT)  // Exclude from JSON if absent
//    @JsonSetter(nulls = Nulls.FAIL)    // FAIL setting if the value is null
//    private UUID id = null;
//
//    @JsonProperty("title")
//
//    @JsonInclude(JsonInclude.Include.NON_ABSENT)  // Exclude from JSON if absent
//    @JsonSetter(nulls = Nulls.FAIL)    // FAIL setting if the value is null
//    private String title = null;
//
//    @JsonProperty("description")
//
//    @JsonInclude(JsonInclude.Include.NON_ABSENT)  // Exclude from JSON if absent
//    @JsonSetter(nulls = Nulls.FAIL)    // FAIL setting if the value is null
//    private String description = null;
//
//    @JsonProperty("thumbnail")
//
//    @JsonInclude(JsonInclude.Include.NON_ABSENT)  // Exclude from JSON if absent
//    @JsonSetter(nulls = Nulls.FAIL)    // FAIL setting if the value is null
//    private String thumbnail = null;
//
//    @JsonProperty("instructorId")
//
//    @JsonInclude(JsonInclude.Include.NON_ABSENT)  // Exclude from JSON if absent
//    @JsonSetter(nulls = Nulls.FAIL)    // FAIL setting if the value is null
//    private UUID instructorId = null;
//
//    @JsonProperty("createdAt")
//
//    @JsonInclude(JsonInclude.Include.NON_ABSENT)  // Exclude from JSON if absent
//    @JsonSetter(nulls = Nulls.FAIL)    // FAIL setting if the value is null
//    private OffsetDateTime createdAt = null;
//
//    @JsonProperty("updatedAt")
//
//    @JsonInclude(JsonInclude.Include.NON_ABSENT)  // Exclude from JSON if absent
//    @JsonSetter(nulls = Nulls.FAIL)    // FAIL setting if the value is null
//    private OffsetDateTime updatedAt = null;
//
//
//    public Course id(UUID id) {
//
//        this.id = id;
//        return this;
//    }
//
//    /**
//     * Get id
//     * @return id
//     **/
//
//    @Schema(description = "")
//
//    @Valid
//    public UUID getId() {
//        return id;
//    }
//
//
//
//    public void setId(UUID id) {
//        this.id = id;
//    }
//
//    public Course title(String title) {
//
//        this.title = title;
//        return this;
//    }
//
//    /**
//     * Get title
//     * @return title
//     **/
//
//    @Schema(description = "")
//
//    public String getTitle() {
//        return title;
//    }
//
//
//
//    public void setTitle(String title) {
//        this.title = title;
//    }
//
//    public Course description(String description) {
//
//        this.description = description;
//        return this;
//    }
//
//    /**
//     * Get description
//     * @return description
//     **/
//
//    @Schema(description = "")
//
//    public String getDescription() {
//        return description;
//    }
//
//
//
//    public void setDescription(String description) {
//        this.description = description;
//    }
//
//    public Course thumbnail(String thumbnail) {
//
//        this.thumbnail = thumbnail;
//        return this;
//    }
//
//    /**
//     * Get thumbnail
//     * @return thumbnail
//     **/
//
//    @Schema(description = "")
//
//    public String getThumbnail() {
//        return thumbnail;
//    }
//
//
//
//    public void setThumbnail(String thumbnail) {
//        this.thumbnail = thumbnail;
//    }
//
//    public Course instructorId(UUID instructorId) {
//
//        this.instructorId = instructorId;
//        return this;
//    }
//
//    /**
//     * Get instructorId
//     * @return instructorId
//     **/
//
//    @Schema(description = "")
//
//    @Valid
//    public UUID getInstructorId() {
//        return instructorId;
//    }
//
//
//
//    public void setInstructorId(UUID instructorId) {
//        this.instructorId = instructorId;
//    }
//
//    public Course createdAt(OffsetDateTime createdAt) {
//
//        this.createdAt = createdAt;
//        return this;
//    }
//
//    /**
//     * Get createdAt
//     * @return createdAt
//     **/
//
//    @Schema(description = "")
//
//    @Valid
//    public OffsetDateTime getCreatedAt() {
//        return createdAt;
//    }
//
//
//
//    public void setCreatedAt(OffsetDateTime createdAt) {
//        this.createdAt = createdAt;
//    }
//
//    public Course updatedAt(OffsetDateTime updatedAt) {
//
//        this.updatedAt = updatedAt;
//        return this;
//    }
//
//    /**
//     * Get updatedAt
//     * @return updatedAt
//     **/
//
//    @Schema(description = "")
//
//    @Valid
//    public OffsetDateTime getUpdatedAt() {
//        return updatedAt;
//    }
//
//
//
//    public void setUpdatedAt(OffsetDateTime updatedAt) {
//        this.updatedAt = updatedAt;
//    }
//
//    @Override
//    public boolean equals(java.lang.Object o) {
//        if (this == o) {
//            return true;
//        }
//        if (o == null || getClass() != o.getClass()) {
//            return false;
//        }
//        Course course = (Course) o;
//        return Objects.equals(this.id, course.id) &&
//                Objects.equals(this.title, course.title) &&
//                Objects.equals(this.description, course.description) &&
//                Objects.equals(this.thumbnail, course.thumbnail) &&
//                Objects.equals(this.instructorId, course.instructorId) &&
//                Objects.equals(this.createdAt, course.createdAt) &&
//                Objects.equals(this.updatedAt, course.updatedAt);
//    }
//
//    @Override
//    public int hashCode() {
//        return Objects.hash(id, title, description, thumbnail, instructorId, createdAt, updatedAt);
//    }
//
//    @Override
//    public String toString() {
//        StringBuilder sb = new StringBuilder();
//        sb.append("class Course {\n");
//
//        sb.append("    id: ").append(toIndentedString(id)).append("\n");
//        sb.append("    title: ").append(toIndentedString(title)).append("\n");
//        sb.append("    description: ").append(toIndentedString(description)).append("\n");
//        sb.append("    thumbnail: ").append(toIndentedString(thumbnail)).append("\n");
//        sb.append("    instructorId: ").append(toIndentedString(instructorId)).append("\n");
//        sb.append("    createdAt: ").append(toIndentedString(createdAt)).append("\n");
//        sb.append("    updatedAt: ").append(toIndentedString(updatedAt)).append("\n");
//        sb.append("}");
//        return sb.toString();
//    }
//
//    /**
//     * Convert the given object to string with each line indented by 4 spaces
//     * (except the first line).
//     */
//    private String toIndentedString(java.lang.Object o) {
//        if (o == null) {
//            return "null";
//        }
//        return o.toString().replace("\n", "\n    ");
//    }
//}