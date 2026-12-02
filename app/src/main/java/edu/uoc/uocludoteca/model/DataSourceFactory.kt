package edu.uoc.uocludoteca.model

object DataSourceFactory {

    fun getDataSource(type: DataSource.DataSourceType): DataSource {
        return when (type) {
            DataSource.DataSourceType.HARDCODED -> DataSourceHardcoded.getInstance()
            DataSource.DataSourceType.FIRESTORE -> DataSourceFirebase.getInstance()
            else -> throw IllegalArgumentException("Unknown data source type: $type")
        }
    }
}
