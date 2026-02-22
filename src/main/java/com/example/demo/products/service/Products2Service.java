package com.example.demo.products.service;

import com.example.demo.products.dto.Products2Req;
import com.example.demo.products.dto.SallProductReq;
import com.example.demo.products.entity.CategoriesEntity;
import com.example.demo.products.entity.Products2Entity;
import com.example.demo.products.repository.CategoriesRepository;
import com.example.demo.products.repository.Products2Repository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


@Service
public class Products2Service {

    private final Products2Repository products2Repository;
    private  final CategoriesRepository categoriesRepository;

    public Products2Service(Products2Repository products2Repository, CategoriesRepository categoriesRepository) {
        this.products2Repository = products2Repository;
        this.categoriesRepository = categoriesRepository;
    }

    public void createProducts2(Products2Req products2Req){
        Products2Entity products2Entity = new Products2Entity();
        products2Entity.setCategoryId(products2Req.getCategoryId());
        products2Entity.setName(products2Req.getName());
        products2Entity.setDescription(products2Req.getDescription());
        products2Entity.setPrice(products2Req.getPrice());
        products2Entity.setStock(products2Req.getStock());
        products2Repository.save(products2Entity);
    }

    public List<Products2Req> fineAllProducts2() {

        List<Products2Req> products2Req = new ArrayList<>();
        List<Products2Entity> products2ReqList = (List<Products2Entity>) products2Repository.findAll();
//        Long id = 0L;
//        CategoriesEntity c = categoriesRepository.findById(id).get();
        for (int i = 0; i < products2ReqList.size(); i++) {
            Products2Req products2Req1 = new Products2Req();
            products2Req1.setId(products2ReqList.get(i).getId());
            products2Req1.setName(products2ReqList.get(i).getName());
            products2Req1.setDescription(products2ReqList.get(i).getDescription());
            products2Req1.setPrice(products2ReqList.get(i).getPrice());
            products2Req1.setStock(products2ReqList.get(i).getStock());
            products2Req.add(products2Req1);

        }
        return products2Req;
    }

    public void sellProduct(SallProductReq sellProductReq) {
        // 1. เช็คว่าเจอสินค้าหรือไม่
        // ค้นหาสินค้าจาก Database
        Products2Entity product = products2Repository.findById(sellProductReq.getPrductId()).orElse(null);
        if (product == null) {
            System.out.println("ไม่พบสินค้าในระบบ");
            return;
        }
        // 2. เช็คจำนวนสินค้า (Stock) ก่อนว่ามีในระบบหรือไม่
        if (product.getStock() <= 0) {
            System.out.println("สินค้าหมด (Out of stock)");
            return;
        }
        // 3. เช็คเงินที่มีอยู่ว่ามีค่ามากกว่า 0 หรือไม่
        if (sellProductReq.getMyMonry() == null || sellProductReq.getMyMonry().compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("จำนวนเงินของคุณไม่ถูกต้อง");
            return;
        }
        // 4. เช็คจำนวนสินค้าที่จะซื้อ (ต้องมากกว่า 0 และไม่เกินสต๊อกที่มี)
        if (sellProductReq.getNumberOfProduct() <= 0) {
            System.out.println("จำนวนที่ต้องการซื้อต้องมากกว่า 0");
            return;
        }
        if (sellProductReq.getNumberOfProduct() > product.getStock()) {
            System.out.println("จำนวนสินค้าในสต๊อกไม่เพียงพอ (มีอยู่: " + product.getStock() + " ชิ้น)");
            return;
        }
        // 5. คิดผลรวมของสินค้าที่จะซื้อ และตรวจสอบกับเงินที่มี
        BigDecimal totalPrice = product.getPrice().multiply(new BigDecimal(sellProductReq.getNumberOfProduct()));
        if (sellProductReq.getMyMonry().compareTo(totalPrice) < 0) {
            System.out.println("ยอดเงินไม่เพียงพอ (ราคารวม: " + totalPrice + ", เงินที่มี: " + sellProductReq.getMyMonry() + ")");
            return; // หยุดการทำงาน
        }
        // 6. ผ่านทุกเงื่อนไข -> ทำการหักสต๊อกและบันทึกลง Database สินค้าในสต๊อก - สินค้าในตะกร้า
        product.setStock((int) (product.getStock() - sellProductReq.getNumberOfProduct()));
        products2Repository.save(product);
        System.out.println("สั่งซื้อสำเร็จ! ยอดรวม: " + totalPrice + " | สต๊อกคงเหลือ: " + product.getStock());
    }

}
