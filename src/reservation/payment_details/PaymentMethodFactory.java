package reservation.payment_details;

public final class PaymentMethodFactory {
    public enum Type {
        VISA,
        MASTERCARD,
        AMERICAN_EXPRESS,
        JCB,
        UNIONPAY
    }

    private PaymentMethodFactory() {
    }

    public static Payment create(Type type) {
        if (type == null) {
            throw new IllegalArgumentException("Payment method type cannot be null");
        }

        switch (type) {
            case VISA:
                return new Visa();
            case MASTERCARD:
                return new Mastercard();
            case AMERICAN_EXPRESS:
                return new AmericanExpressDemoPayment();
            case JCB:
                return new JcbDemoPayment();
            case UNIONPAY:
                return new UnionPayDemoPayment();
            default:
                throw new IllegalArgumentException("Unsupported payment method: " + type);
        }
    }

    private static class DemoCardPayment implements Payment {
        @Override
        public boolean processPayment(double totalPrice, CardDetails card) {
            if (card == null) {
                throw new IllegalArgumentException("Card details cannot be null");
            }
            if (card.cardNumber == null || !card.cardNumber.matches("\\d+")) {
                throw new IllegalArgumentException("Card number must contain numbers only");
            }
            if (card.cardNumber.length() < 12) {
                throw new IllegalArgumentException("Card number must be at least 12 digits");
            }
            if (card.cvv <= 0) {
                throw new IllegalArgumentException("Invalid CVV");
            }
            return true;
        }
    }

    private static final class AmericanExpressDemoPayment extends DemoCardPayment {
    }

    private static final class JcbDemoPayment extends DemoCardPayment {
    }

    private static final class UnionPayDemoPayment extends DemoCardPayment {
    }
}
