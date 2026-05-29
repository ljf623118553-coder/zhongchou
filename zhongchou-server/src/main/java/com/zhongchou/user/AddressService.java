package com.zhongchou.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhongchou.entity.UserAddress;
import com.zhongchou.mapper.UserAddressMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final UserAddressMapper addressMapper;

    public List<UserAddress> listByUserId(Long userId) {
        return addressMapper.selectList(
                new LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId)
                        .orderByDesc(UserAddress::getIsDefault)
                        .orderByDesc(UserAddress::getUpdatedAt)
        );
    }

    @Transactional
    public Long saveAddress(Long userId, UserAddress address) {
        address.setUserId(userId);
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            clearDefault(userId);
        }
        if (address.getId() != null) {
            addressMapper.updateById(address);
        } else {
            addressMapper.insert(address);
        }
        return address.getId();
    }

    public void deleteAddress(Long userId, Long addressId) {
        UserAddress address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new IllegalArgumentException("地址不存在");
        }
        addressMapper.deleteById(addressId);
    }

    private void clearDefault(Long userId) {
        List<UserAddress> addresses = listByUserId(userId);
        for (UserAddress addr : addresses) {
            if (addr.getIsDefault() != null && addr.getIsDefault() == 1) {
                addr.setIsDefault(0);
                addressMapper.updateById(addr);
            }
        }
    }
}
