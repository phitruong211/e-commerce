package ecommerce.ecommerce_ass1.repository.specification;

import ecommerce.ecommerce_ass1.model.dto.product.SortProductRequestDTO;
import ecommerce.ecommerce_ass1.model.entity.ProductEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class ProductEntitySpecification {
    public static Specification<ProductEntity> getSearchSpecification(SortProductRequestDTO request) {
        /*Specification là một giao diện sử dụng 3 đối tượng root, query, và cb
         để xây dựng một câu truy vấn động bằng logic if else

         - các thành phần
           + root là đại diện cho entity được khai báo
           + query ( ít đuọc sử dụng) chỉ sử dụng khi cần SQL ( DISTINCT, GROUPBY, tăng giảm dần nếu không sử dụng page)
           + cb để tạo ra các phép toán so sánh
        */
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            // Predicate đại diện cho một vế của câu điều kiện so sánh
            // search keywork trc
            if (request.getSearching()!= null) {
                predicates.add(cb.like(cb.lower(root.get("productName")), "%" + request.getSearching().toLowerCase() + "%"));
            }
            // qua dòng này chúng ta có product.product_name like %input%
            if (request.getCategory() != null ) {
                predicates.add(cb.equal(root.get("category").get("id"), request.getCategory()));
            }
            // nếu chỉ có min Price thì không giới hạn max price
            if (request.getMinPrice() != null ) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), request.getMinPrice()));
            }
            // nếu có cả 2 thì băm cả 2
            if (request.getMaxPrice() != null ) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), request.getMaxPrice()));
            }
            //bỏ Stock vì không cần thiết lắm bad UX
            //tăng giá dần, giảm giá dần
            if(request.getDirection() != null){
                if(request.getDirection().equals("asc")){
                    query.orderBy(cb.asc(root.get("price")));
                }else{
                    query.orderBy(cb.desc(root.get("price")));
                }
            }
            /*
            sau khi qua các đk này
            [
              product_name LIKE '%iphone%',
              category_id = 3,
              price >= 100,
              price <= 500
            ]
             */
            // bước cuối cùng chuyển list thành mảng,
            // quy định kiểu dữ liệu là Predicate[] nếu predicates.toArray() thì sẽ bị lỗi vì mặc định trã về Object[]
            return cb.and(predicates.toArray(Predicate[]::new)); // nếu mảng trống thì lệnh where sẽ là true
            // cấu trúc mới này array size sẽ được java truyền lambda theo size của list phía trươc
            //return cb.and(predicates.toArray(new Predicate[0])); giống nhưng cấu trúc này kiểu cũ
        };
    }
}
