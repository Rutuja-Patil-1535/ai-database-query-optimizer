# Database Query Optimizer — starter RAG knowledge base

This starter corpus contains focused text documents for PostgreSQL, MySQL, MongoDB, and Apache Cassandra.

## Folder layout
Each database has four topic files:
- indexing.txt
- query-optimization.txt
- execution-plans.txt
- data-modeling.txt

## How to use
Copy the `knowledge` folder into `src/main/resources/` in your Spring Boot project.

The files are starter reference material, not a replacement for the official documentation. Some features vary by database version. Before making version-specific recommendations, collect the target database version and verify the relevant official documentation.

## Important retrieval design
When ingesting each file, attach metadata such as:
- databaseType: POSTGRESQL, MYSQL, MONGODB, or CASSANDRA
- topic: INDEXING, QUERY_OPTIMIZATION, EXECUTION_PLANS, or DATA_MODELING
- source: curated-starter-knowledge
- versionScope: GENERAL (verify version-specific behavior)

Keep user queries, schemas, execution plans, credentials, and private data out of this static knowledge corpus. Supply user-provided query/schema/diagnostics at request time as runtime context. Never store database credentials in the vector store.

## Suggested next steps
1. Load each file as a Spring AI Document.
2. Attach metadata based on its folder and filename.
3. Split longer documents into meaningful chunks.
4. Add the chunks to ChromaDB.
5. Test retrieval with database-specific queries and inspect whether the returned chunks are relevant.
6. Add document IDs or a replace/update strategy before repeatedly ingesting the same corpus, to avoid duplicate chunks.
