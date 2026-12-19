package com.skulk.cms.domain.entity.userType;

import com.skulk.cms.domain.entity.User;
import lombok.Builder;
import lombok.Value;

@Builder(toBuilder = true, setterPrefix = "set")
@Value
public class Institute {
    Long id;
    User userId;
    String cnpj;
    String name;
    String officialAddress;
}