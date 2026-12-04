package com.datatab.exception;

import java.util.List;

public record ErrorResponse(String message, List<ErrorItem> errorItemList) {
}
