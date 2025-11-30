package org.codecraft.model;

import lombok.Data;
import java.util.List;

@Data
public class UserVehicleItem {
    public Long userVehicleId;
    public Long typeVehicleId;
    public String name;
    public List<UserFileInfo> fileType;
}

