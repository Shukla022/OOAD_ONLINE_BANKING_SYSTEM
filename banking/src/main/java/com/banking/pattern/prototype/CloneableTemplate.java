package com.banking.pattern.prototype;

import java.math.BigDecimal;

public interface CloneableTemplate extends Cloneable {
    CloneableTemplate clone();
}
