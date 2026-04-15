-- Performance Indexes for frequently searched/sorted fields

-- Index for searching posts by title (Linear -> Indexed Search)
CREATE INDEX IF NOT EXISTS idx_post_title ON Posts(title);

-- Index for filtering posts by status
CREATE INDEX IF NOT EXISTS idx_post_status ON Posts(status);

-- Index for author lookups
CREATE INDEX IF NOT EXISTS idx_post_author ON Posts(author_id);

-- Index for tag lookups
CREATE INDEX IF NOT EXISTS idx_tag_name ON Tags(tag_name);

-- Index for username lookups (login performance)
CREATE INDEX IF NOT EXISTS idx_user_username ON Users(username);
