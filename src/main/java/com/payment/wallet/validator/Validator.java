package com.payment.wallet.validator;

@FunctionalInterface
public interface Validator<T> {

    enum ValidatorResponse {
        SUCCESS, INACTIVE_ACCOUNT, INVALID_AMOUNT, INSUFFICIENT_BALANCE
    }

    ValidatorResponse apply(T t);

    default Validator<T> and(Validator<T> other) {
        return t -> {
            ValidatorResponse result = this.apply(t);
            return result.equals(ValidatorResponse.SUCCESS) ? other.apply(t) : result;
        };
    }
}
