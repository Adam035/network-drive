package io.github.adam035.networkdrive.domain.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Access {

    private String id;

    private User user;

    private Directory volume;

}
