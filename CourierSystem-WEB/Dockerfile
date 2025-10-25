# 1. Base image olarak nginx kullanıyoruz
FROM nginx:alpine

# 2. Mevcut nginx default html dizinini temizle
RUN rm -rf /usr/share/nginx/html/*

# 3. Localdeki tüm frontend dosyalarını konteynere kopyala
COPY . /usr/share/nginx/html

# 4. Nginx container açıldığında default olarak çalışacak
EXPOSE 80

# 5. Nginx çalıştır
CMD ["nginx", "-g", "daemon off;"]
