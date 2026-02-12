package com.tariffe.common.core.utils;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for JsonUtils.
 */
class JsonUtilsTest {

    @Test
    @DisplayName("Should serialize object to JSON")
    void should_serialize_object_to_json() {
        TestObject obj = new TestObject("test", 123);

        String json = JsonUtils.toJson(obj);

        assertThat(json).isNotNull();
        assertThat(json).contains("\"name\":\"test\"");
        assertThat(json).contains("\"value\":123");
    }

    @Test
    @DisplayName("Should return null when serializing null object")
    void should_return_null_when_serializing_null_object() {
        String json = JsonUtils.toJson(null);

        assertThat(json).isNull();
    }

    @Test
    @DisplayName("Should deserialize JSON to object")
    void should_deserialize_json_to_object() {
        String json = "{\"name\":\"test\",\"value\":123}";

        TestObject obj = JsonUtils.fromJson(json, TestObject.class);

        assertThat(obj).isNotNull();
        assertThat(obj.getName()).isEqualTo("test");
        assertThat(obj.getValue()).isEqualTo(123);
    }

    @Test
    @DisplayName("Should return null when deserializing null or empty JSON")
    void should_return_null_when_deserializing_null_or_empty_json() {
        assertThat(JsonUtils.fromJson(null, TestObject.class)).isNull();
        assertThat(JsonUtils.fromJson("", TestObject.class)).isNull();
    }

    @Test
    @DisplayName("Should serialize to pretty JSON")
    void should_serialize_to_pretty_json() {
        TestObject obj = new TestObject("test", 123);

        String json = JsonUtils.toPrettyJson(obj);

        assertThat(json).isNotNull();
        assertThat(json).contains("\n");
        assertThat(json).contains("  ");
    }

    @Test
    @DisplayName("Should deserialize JSON list")
    void should_deserialize_json_list() {
        String json = "[{\"name\":\"a\",\"value\":1},{\"name\":\"b\",\"value\":2}]";

        List<TestObject> list = JsonUtils.fromJsonList(json, TestObject.class);

        assertThat(list).hasSize(2);
        assertThat(list.get(0).getName()).isEqualTo("a");
        assertThat(list.get(1).getName()).isEqualTo("b");
    }

    @Test
    @DisplayName("Should deserialize JSON to map")
    void should_deserialize_json_to_map() {
        String json = "{\"name\":\"test\",\"value\":123,\"nested\":{\"key\":\"val\"}}";

        Map<String, Object> map = JsonUtils.fromJsonToMap(json);

        assertThat(map).isNotNull();
        assertThat(map.get("name")).isEqualTo("test");
        assertThat(map.get("value")).isEqualTo(123);
    }

    @Test
    @DisplayName("Should handle LocalDateTime serialization")
    void should_handle_local_date_time_serialization() {
        TestObjectWithDate obj = new TestObjectWithDate(LocalDateTime.of(2025, 2, 12, 10, 30, 0));

        String json = JsonUtils.toJson(obj);

        assertThat(json).contains("2025-02-12T10:30:00");
    }

    @Test
    @DisplayName("Should handle LocalDateTime deserialization")
    void should_handle_local_date_time_deserialization() {
        String json = "{\"dateTime\":\"2025-02-12T10:30:00\"}";

        TestObjectWithDate obj = JsonUtils.fromJson(json, TestObjectWithDate.class);

        assertThat(obj.getDateTime()).isEqualTo(LocalDateTime.of(2025, 2, 12, 10, 30, 0));
    }

    @Test
    @DisplayName("Should ignore unknown properties during deserialization")
    void should_ignore_unknown_properties_during_deserialization() {
        String json = "{\"name\":\"test\",\"value\":123,\"unknownField\":\"ignored\"}";

        TestObject obj = JsonUtils.fromJson(json, TestObject.class);

        assertThat(obj.getName()).isEqualTo("test");
        assertThat(obj.getValue()).isEqualTo(123);
    }

    @Test
    @DisplayName("Should exclude null values from serialization")
    void should_exclude_null_values_from_serialization() {
        TestObject obj = new TestObject(null, 123);

        String json = JsonUtils.toJson(obj);

        assertThat(json).doesNotContain("name");
        assertThat(json).contains("\"value\":123");
    }

    // Test helper classes
    @lombok.Data
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    static class TestObject {
        private String name;
        private Integer value;
    }

    @lombok.Data
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    static class TestObjectWithDate {
        private LocalDateTime dateTime;
    }
}
