package com.prepdeploy.dto.associate;

/**
 * Request DTO for assigning or clearing an associate's selected client account.
 * Passing {@code accountId: null} clears the selected client account.
 */
public class SelectAccountRequest {

    private Long accountId;

    public SelectAccountRequest() {
    }

    public SelectAccountRequest(Long accountId) {
        this.accountId = accountId;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }
}
