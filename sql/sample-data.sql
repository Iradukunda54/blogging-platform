-- Seed data for testing

-- 1. Users
INSERT INTO Users (username, email, password, role) VALUES 
('admin', 'admin@blog.com', 'admin123', 'Admin'),
('blogger', 'blogger@blog.com', 'blogger123', 'Blogger'),
('reader', 'reader@blog.com', 'reader123', 'Reader')
ON CONFLICT (username) DO NOTHING;

-- 2. Tags
INSERT INTO Tags (tag_name) VALUES 
('Java'), ('PostgreSQL'), ('Algorithms'), ('Performance')
ON CONFLICT (tag_name) DO NOTHING;

-- 3. Sample Posts
INSERT INTO Posts (title, content, author_id, status) VALUES 
('Optimizing Query Performance', 'In this article, we explore indexing...', 2, 'Published'),
('Java Collections Deep Dive', 'Understanding HashMaps and Lists...', 2, 'Published'),
('Restructuring for DSA', 'Using specialized packages for algorithms...', 2, 'Draft')
ON CONFLICT DO NOTHING;

-- 4. Sample Comments
INSERT INTO Comments (post_id, user_id, content) VALUES
(1, 3, 'Great article! Indexing really helps.'),
(2, 3, 'Very clear explanation of HashMaps.')
ON CONFLICT DO NOTHING;
