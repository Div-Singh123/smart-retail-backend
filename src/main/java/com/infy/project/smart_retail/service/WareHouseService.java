package com.infy.project.smart_retail.service;

import com.infy.project.smart_retail.dto.warehousedto.WareHouseDTO;
import com.infy.project.smart_retail.exception.UserException;
import com.infy.project.smart_retail.exception.WareHouseException;

public interface WareHouseService {

    Boolean registerWareHouse(WareHouseDTO wareHouseDTO) throws UserException;
    WareHouseDTO getWareHouse(Integer userId) throws UserException, WareHouseException;
    void deleteWareHouse(Integer wareHouseId) throws WareHouseException, UserException;
    void updateWareHouse(WareHouseDTO wareHouseDTO) throws WareHouseException, UserException;

}
