CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    customer_id UUID NOT NULL,
    store_id UUID NOT NULL,
    merchant_ref VARCHAR(32) NOT NULL UNIQUE,
    amount DECIMAL(19,4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL,
    provider_transaction_id VARCHAR(255),
    gateway_url VARCHAR(255),
    gateway_method VARCHAR(20),
    gateway_domain VARCHAR(20) DEFAULT 'DDA',
    gateway_data TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE order_payments (
    id BIGSERIAL PRIMARY KEY,
    payment_id BIGINT NOT NULL REFERENCES payments(id) ON DELETE CASCADE,
    order_id UUID NOT NULL,
    amount DECIMAL(19,4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_payments_customer ON payments(customer_id);
CREATE INDEX idx_payments_store ON payments(store_id);
CREATE INDEX idx_payments_status ON payments(status);
CREATE INDEX idx_order_payments_payment ON order_payments(payment_id);
CREATE INDEX idx_order_payments_order ON order_payments(order_id);
