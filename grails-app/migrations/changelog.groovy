databaseChangeLog = {
    changeSet(author: 'demo', id: '001-create-book-table') {
        createTable(tableName: 'book') {
            column(name: 'id', type: 'BIGINT', autoIncrement: true) {
                constraints(primaryKey: true, nullable: false)
            }
            column(name: 'version', type: 'BIGINT')
            column(name: 'title', type: 'VARCHAR(255)', remarks: 'Book title') {
                constraints(nullable: false)
            }
            column(name: 'author', type: 'VARCHAR(255)', remarks: 'Book author')
            column(name: 'date_created', type: 'TIMESTAMP')
            column(name: 'last_updated', type: 'TIMESTAMP')
        }
    }
}
