package com.example.mobile_dev_project

import com.example.mobile_dev_project.data.remote.AttractionDto
import com.example.mobile_dev_project.data.remote.toPreview
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class AttractionDetailsMappingTest {
    private val json = Json { ignoreUnknownKeys = true }
    @Test fun resolvedPlaceMapsAllFields() {
        val raw = requireNotNull(javaClass.getResource("/attraction-details.json")).readText()
        val response = json.decodeFromString<AttractionDto>(raw)
        val entity = response.toPreview()
        assertEquals("Q18159614", entity.xid)
        assertEquals("A Conversation with Oscar Wilde", entity.name)
        assertEquals("historic", entity.category)
        assertEquals("https://upload.wikimedia.org/wikipedia/commons/thumb/e/e7/A_Conversation_With_Oscar_Wilde_-_London_-_240404.jpg/330px-A_Conversation_With_Oscar_Wilde_-_London_-_240404.jpg", entity.image)
        assertEquals(-0.1258939951658249, entity.lon!!, 0.1)
        assertEquals(51.50870132446289, entity.lat!!, 0.1)
    }
}
