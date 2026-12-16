-- Messaging service initial schema.
--
-- conversations link a customer and a store (optionally anchored to an order),
-- one thread per (customer, store, order) triple; messages carry the chat.

CREATE TABLE conversations (
    id            UUID PRIMARY KEY,
    customer_id   UUID NOT NULL,
    store_id      UUID NOT NULL,
    order_id      UUID,
    subject       VARCHAR(255),
    created_at    TIMESTAMPTZ NOT NULL,
    updated_at    TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_conversations_customer_id ON conversations (customer_id);
CREATE INDEX idx_conversations_store_id ON conversations (store_id);
CREATE UNIQUE INDEX uq_conversations_customer_store_order
    ON conversations (customer_id, store_id, order_id)
    WHERE order_id IS NOT NULL;

CREATE TABLE messages (
    id              UUID PRIMARY KEY,
    conversation_id UUID NOT NULL,
    sender_id       UUID NOT NULL,
    sender_type     VARCHAR(20) NOT NULL,
    content         TEXT NOT NULL,
    is_read         BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_messages_conversation FOREIGN KEY (conversation_id)
        REFERENCES conversations (id) ON DELETE CASCADE
);

CREATE INDEX idx_messages_conversation_id ON messages (conversation_id);
CREATE INDEX idx_messages_sender_id ON messages (sender_id);
