package com.saugat.universitybot.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PKEntityTest {

    static class TestEntity extends PKEntity {
        public TestEntity() {}
        public TestEntity(Long id) {
            this.setId(id);
        }
    }

    @Test
    void testDefaultConstructor() {
        TestEntity entity = new TestEntity();
        assertNull(entity.getId());
    }

    @Test
    void testSettersAndGetters() {
        TestEntity entity = new TestEntity();
        entity.setId(123L);
        assertEquals(123L, entity.getId());
    }

    @Test
    void testEqualsWithSameId() {
        TestEntity entity1 = new TestEntity(1L);
        TestEntity entity2 = new TestEntity(1L);
        assertEquals(entity1, entity2);
    }

    @Test
    void testEqualsWithDifferentIds() {
        TestEntity entity1 = new TestEntity(1L);
        TestEntity entity2 = new TestEntity(2L);
        assertNotEquals(entity1, entity2);
    }

    @Test
    void testEqualsWithNullId() {
        TestEntity entity1 = new TestEntity();
        TestEntity entity2 = new TestEntity();
        assertNotEquals(entity1, entity2);
    }

    @Test
    void testEqualsWithItself() {
        TestEntity entity = new TestEntity(1L);
        assertEquals(entity, entity);
    }

    @Test
    void testEqualsWithNull() {
        TestEntity entity = new TestEntity(1L);
        assertNotEquals(entity, null);
    }

    @Test
    void testEqualsWithDifferentClass() {
        TestEntity entity = new TestEntity(1L);
        assertNotEquals(entity, "string");
    }

    @Test
    void testHashCode() {
        TestEntity entity1 = new TestEntity(1L);
        TestEntity entity2 = new TestEntity(1L);
        assertEquals(entity1.hashCode(), entity2.hashCode());
    }

    @Test
    void testToString() {
        TestEntity entity = new TestEntity(1L);
        String toString = entity.toString();
        assertTrue(toString.contains("TestEntity"));
        assertTrue(toString.contains("id=1"));
    }
}
