-- Case-insensitive text, for usernames and tag names.
CREATE EXTENSION IF NOT EXISTS citext;

-- Trigram indexes, for fuzzy matching on titles in search.
CREATE EXTENSION IF NOT EXISTS pg_trgm;
