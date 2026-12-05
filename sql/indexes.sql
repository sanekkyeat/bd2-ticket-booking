-- Etapa 4: Indecsi pentru optimizarea interogarilor critice

CREATE INDEX IF NOT EXISTS idx_events_venue_status_genre_date
    ON events (venue_id, status, genre, event_date);

CREATE INDEX IF NOT EXISTS idx_tickets_booking_used
    ON tickets (booking_id, is_used);

ANALYZE events;
ANALYZE tickets;