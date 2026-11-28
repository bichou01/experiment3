import { test, expect } from '@playwright/test'
import fs from 'node:fs'
test('real inventory workflow, images, navigation and responsive pages',async({page,request})=>{
 fs.mkdirSync('../docs/screenshots',{recursive:true})
 const errors=[];page.on('pageerror',e=>errors.push(e.message))
 const original=await (await request.get('http://localhost:8081/api/products/stats')).json()
 await page.goto('/');await expect(page.getByText('Loading your inventory...')).toHaveCount(0)
 await page.screenshot({path:'../docs/screenshots/01-dashboard.png',fullPage:true})
 await page.goto('/products');await expect(page.locator('.product-card')).toHaveCount(original.totalProducts)
 await page.locator('.actual-image').first().waitFor();await page.waitForFunction(()=>[...document.querySelectorAll('.actual-image')].every(i=>i.complete&&i.naturalWidth>0))
 await page.screenshot({path:'../docs/screenshots/02-collection.png',fullPage:true})
 const search=page.locator('input').first();await search.fill('Headphones');await expect(page.locator('.product-card')).toHaveCount(1);await search.fill('')
 // Category buttons retain the existing catalogue interaction.
 await page.getByRole('button',{name:'Furniture',exact:true}).click();await expect(page.locator('.product-card')).toHaveCount(1)
 await page.goto('/products/new');await page.screenshot({path:'../docs/screenshots/03-add-product.png',fullPage:true})
 const name='Browser fixture '+Date.now();let id
 try{
 await page.getByLabel('Product name',{exact:true}).fill(name);await page.getByLabel('Description',{exact:true}).fill('Browser integration test');await page.getByLabel('Category',{exact:true}).fill('Test');await page.getByLabel('Unit price ($)').fill('25.50');await page.getByLabel('Stock quantity').fill('2')
 await page.getByRole('button',{name:'Upload image',exact:true}).click();await page.getByLabel('Select photograph').setInputFiles('../backend/uploads/headphones.jpg');await expect(page.locator('.form-preview img')).toBeVisible()
 await page.getByRole('button',{name:'Create product',exact:true}).click();await expect(page).toHaveURL(/\/products\/\d+/);id=Number(new URL(page.url()).pathname.split('/').pop());await expect(page.getByRole('heading',{name})).toBeVisible()
 await page.screenshot({path:'../docs/screenshots/04-product-details.png',fullPage:true});await page.reload();await expect(page.getByRole('heading',{name})).toBeVisible()
 await page.getByRole('link',{name:'Edit product',exact:true}).click();await expect(page.getByLabel('Product name',{exact:true})).toHaveValue(name);await page.screenshot({path:'../docs/screenshots/05-edit-product.png',fullPage:true})
 await page.getByLabel('Stock quantity').fill('7');await page.getByRole('button',{name:'Save changes'}).click();await expect(page.getByText('7 units',{exact:true})).toBeVisible()
 // Exercise external URL replacement through the actual form as well.
 await page.getByRole('link',{name:'Edit product',exact:true}).click();await page.getByLabel('External image URL').fill('https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=800');await expect(page.locator('.form-preview img')).toBeVisible();await page.getByRole('button',{name:'Save changes'}).click();await expect(page.getByRole('heading',{name})).toBeVisible()
 const persisted=await (await request.get('http://localhost:8081/api/products/'+id)).json();expect(persisted.imageUrl).toContain('https://images.unsplash.com/')
 await page.goto('/');await expect(page.locator('.stat-card').first()).toContainText(String(original.totalStock+7))
 await page.goto('/products');await page.waitForFunction(()=>[...document.querySelectorAll('.actual-image')].every(i=>i.complete&&i.naturalWidth>0));await page.screenshot({path:'../docs/screenshots/06-product-images.png',fullPage:true})
 await page.goto('/products/'+id);page.once('dialog',d=>d.accept());await page.getByRole('button',{name:'Delete product',exact:true}).click();await expect(page).toHaveURL(/\/products$/);id=null
 await page.setViewportSize({width:390,height:844});await page.goto('/');await page.screenshot({path:'../docs/screenshots/07-mobile.png',fullPage:true});expect(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth)).toBeTruthy();expect(errors).toEqual([])
 }finally{if(id)await request.delete('http://localhost:8081/api/products/'+id)}
})
