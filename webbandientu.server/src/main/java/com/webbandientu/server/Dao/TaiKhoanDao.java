package com.webbandientu.server.Dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.webbandientu.server.Entity.TaiKhoanEntity;



public interface TaiKhoanDao extends JpaRepository<TaiKhoanEntity, String> {

}
