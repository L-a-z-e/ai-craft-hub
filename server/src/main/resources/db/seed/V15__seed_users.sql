-- 시드 콘텐츠용 사용자 계정
INSERT INTO users (id, email, nickname, provider, password_hash, domains, reputation_score, onboarding_completed, created_at, updated_at) VALUES
    ('a0000000-0000-0000-0000-000000000001', 'crafthub-team@seed.aicrafthub.local', 'CraftHub Team', 'EMAIL', '$2a$10$dummyhash000000000000uSeedAccountNoLoginAllowed000000000000', ARRAY['AI', 'Prompt Engineering'], 100, TRUE, NOW(), NOW()),
    ('a0000000-0000-0000-0000-000000000002', 'prompt-master@seed.aicrafthub.local', 'PromptMaster', 'EMAIL', '$2a$10$dummyhash000000000000uSeedAccountNoLoginAllowed000000000000', ARRAY['Prompt Engineering', 'NLP'], 85, TRUE, NOW(), NOW()),
    ('a0000000-0000-0000-0000-000000000003', 'ai-builder@seed.aicrafthub.local', 'AI Builder', 'EMAIL', '$2a$10$dummyhash000000000000uSeedAccountNoLoginAllowed000000000000', ARRAY['Automation', 'DevOps'], 72, TRUE, NOW(), NOW()),
    ('a0000000-0000-0000-0000-000000000004', 'domain-expert@seed.aicrafthub.local', 'DomainExpert', 'EMAIL', '$2a$10$dummyhash000000000000uSeedAccountNoLoginAllowed000000000000', ARRAY['Legal', 'Finance'], 90, TRUE, NOW(), NOW()),
    ('a0000000-0000-0000-0000-000000000005', 'workflow-pro@seed.aicrafthub.local', 'WorkflowPro', 'EMAIL', '$2a$10$dummyhash000000000000uSeedAccountNoLoginAllowed000000000000', ARRAY['Project Management', 'Agile'], 78, TRUE, NOW(), NOW());
