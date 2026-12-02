package edu.uoc.uocludoteca

import edu.uoc.uocludoteca.model.DataSource
import edu.uoc.uocludoteca.model.DataSourceFactory
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressTest {

    @Test
    fun allChallengesCompletedIs100Percent() = runTest {
        val dataSource = DataSourceFactory.getDataSource(DataSource.DataSourceType.HARDCODED)
        dataSource.loadModelAsync()
        dataSource.loadChallengesAsync("1")

        dataSource.getChallenges("1").forEach { it.bValue = true }

        assertEquals(100, dataSource.recalculate("1"))
    }

    @Test
    fun oneOfThreeChallengesIs33Percent() = runTest {
        val dataSource = DataSourceFactory.getDataSource(DataSource.DataSourceType.HARDCODED)
        dataSource.loadModelAsync()
        dataSource.loadChallengesAsync("1")

        dataSource.getChallenges("1").forEach { it.bValue = false }
        dataSource.getChallenges("1")[0].bValue = true

        assertEquals(33, dataSource.recalculate("1"))
    }
}
