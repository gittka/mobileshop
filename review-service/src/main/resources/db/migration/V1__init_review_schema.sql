CREATE TABLE reviews (
    id          UUID PRIMARY KEY,
    customer_id UUID NOT NULL,
    product_id  UUID NOT NULL,
    store_id    UUID,
    order_id    UUID,
    rating      INTEGER NOT NULL,
    title       VARCHAR(255),
    content     TEXT,
    visible     BOOLEAN NOT NULL DEFAULT TRUE,
    flag_count  INTEGER NOT NULL DEFAULT 0,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE UNIQUE INDEX uq_reviews_customer_product ON reviews (customer_id, product_id);
CREATE INDEX idx_reviews_product_id ON reviews (product_id);
CREATE INDEX idx_reviews_store_id ON reviews (store_id);
