INSERT INTO friendship
    (id, requester_typo_id, addressee_id, status, created_at, responded_at)
SELECT UUID_TO_BIN(:id, TRUE),
       requester.id,
       addressee.id,
       'ACCEPTED',
       CURRENT_TIMESTAMP(6),
       CURRENT_TIMESTAMP(6)
FROM `user` requester
JOIN `user` addressee ON addressee.username = :addresseeUsername
WHERE requester.username = :requesterUsername
