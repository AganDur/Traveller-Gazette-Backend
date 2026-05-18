-- CREATE TABLES
DROP TABLE log;
CREATE TABLE log (
    id BIGINT PRIMARY KEY,
    title TEXT NOT NULL,
    game_start_date TEXT NOT NULL,
    game_end_date TEXT NOT NULL,
    session_date DATE NOT NULL,
    start_location TEXT NOT NULL,
    end_location TEXT NOT NULL,
    author TEXT NOT NULL,
    summary TEXT NOT NULL,
    contents TEXT NOT NULL,
    tags TEXT[] NOT NULL
);

DROP TABLE news;
CREATE TABLE news (
    id BIGINT PRIMARY KEY,
    title TEXT NOT NULL,
    author TEXT NOT NULL,
    category TEXT NOT NULL,
    contents TEXT NOT NULL,
    date TEXT NOT NULL,
    location TEXT NOT NULL,
    tags TEXT[] NOT NULL,
    summary TEXT NOT NULL
);

DROP TABLE resource;
CREATE TABLE resource (
    id BIGINT PRIMARY KEY,
    name TEXT NOT NULL,
    current INTEGER NOT NULL,
    critical INTEGER NOT NULL
);

-- INSERT DATA

-- Log entries (game_date used for both game_start_date and game_end_date, location used for both start_location and end_location)
INSERT INTO log (session_date, id, author, contents, end_location, game_end_date, game_start_date, start_location, summary, title, tags) 
VALUES ('2025-12-07', 1, 'Mhattiiaez Kulmanis', '<h1>Title</h1><p>Content</p>', 'Acadie, Old Islands Subsector, Reft 2225', 'Wonday 114 1096', 'Fiday 104 1096', 'Amondiage Starport, Old Islands Subsector, Reft 2325', 'The Travellers reach Amondiage.', 'Session 1 - Into The Rift', ARRAY['Islands in the Rift', 'Introduction']::TEXT[]);

-- News articles
INSERT INTO news (id, title, author, category, contents, date, location, tags, summary) 
VALUES (351, 'Title', 'Redacted', 'General', 'Text', 'Tuday 103 - 1096', 'Secret', ARRAY['tag1']::TEXT[], 'This is just a test article');

INSERT INTO news (id, title, author, category, contents, date, location, tags, summary) 
VALUES (352, 'Title 2', 'Redacted', 'General', 'The body of this article is also just a test', 'Tuday 103 - 1096', 'Secret', ARRAY['tag2']::TEXT[], 'This is just a test article');

INSERT INTO news (id, title, author, category, contents, date, location, tags, summary) 
VALUES (401, 'Title 2', 'Redacted', 'General', 'The body of this article is also just a test', 'Tuday 103 - 1097', 'Secret', ARRAY['tag2']::TEXT[], 'This is just a test article');

-- Resources
INSERT INTO resource (id, name, current, critical) 
VALUES (151, 'Metals', 100, 10);

INSERT INTO resource (id, name, current, critical) 
VALUES (201, 'Metals', 100, 10);

INSERT INTO resource (id, name, current, critical) 
VALUES (202, 'Metals', 100, 10);

