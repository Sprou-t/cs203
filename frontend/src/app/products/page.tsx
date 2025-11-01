"use client";

import { useRouter } from "next/navigation";
import { ProductsTable } from "@/components/products/products-table";

export default function ProductsPage() {
  const router = useRouter();

  const handleAdd = () => {
    router.push("/products/new");
  };

  return <ProductsTable onAdd={handleAdd} />;
}
