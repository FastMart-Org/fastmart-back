package com.org.FastSmart.identity.dto;

import jakarta.validation.constraints.Size;

public record ProfilePatchRequest(@Size(min = 1, max = 150) String fullName, @Size(max = 32) String phone) {
}
