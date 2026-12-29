// Run after ./gradlew check. This uses only the locally generated image fixtures.
const { chromium } = require('playwright')
const { pathToFileURL } = require('node:url')
const fs = require('node:fs')
const assert = require('node:assert/strict')
const { cases, sizes } = require('../src/test/resources/gallery.json')

const dir = 'build/gallery/fixtures/'
const measurements = []
const failures = []
const close = (key, actual, expected) => {
  if (Math.abs(actual-expected)>0.1) failures.push(key+' '+actual+' vs '+expected)
}
async function inspect(page, sample, view) {
  const key = sample.name + ' ' + view
  const {width,height,cells,overflow} = await page.locator('.gallery').evaluate(root => {
    const rect = root.getBoundingClientRect()
    return {
      width:rect.width, height:rect.height, overflow:document.body.scrollWidth>innerWidth,
      cells:[...root.querySelectorAll('img')].map(img => {
        const {x,y,width,height} = img.closest('.slot').getBoundingClientRect()
        const frame=img.getBoundingClientRect()
        return {x:x-rect.x,y:y-rect.y,width,height,imageHeight:frame.height,offset:frame.y-y,natural:[img.naturalWidth,img.naturalHeight],fit:getComputedStyle(img).objectFit}
      })
    }
  })
  assert.ok(!overflow,key+' horizontal overflow')
  assert.equal(cells.length,sample.items.length,key)
  for(const [index,c] of cells.entries()){
    assert.deepEqual(c.natural,sizes[sample.items[index]],key+' order')
    assert.equal(c.fit,cells.length===1?'contain':'cover')
    close(key+' crop center',c.offset,(c.height-c.imageHeight)/2)
    if(index===0 && view==='full' && sample.name==='DCG24')close(key+' cover',c.imageHeight,330.15625)
    if(index===0 && view==='full' && sample.name==='DCG21')close(key+' cover',c.imageHeight,412.703125)
    assert.ok(c.x>=0 && c.y>=0 && c.width>0 && c.height>0 &&
      c.x+c.width<=width+.1 && c.y+c.height<=height+.1,key+' clipped '+JSON.stringify(c))
    for (const other of cells.slice(0,index)) {
      const dx=c.x-other.x-other.width, dy=c.y-other.y-other.height
      assert.ok(dx>=3.9 || dy>=3.9 || other.x-c.x-c.width>=3.9,key+' unexpected overlap or missing gap')
    }
  }
  const first=cells[0],last=cells.at(-1)
  if (cells.length===1) {
    const [w,h]=first.natural
    assert.ok(width<=Math.min(w,600) && height<=Math.min(h,350),key+' upscaled')
    assert.ok(Math.abs(width*h/w-height)<1,key+' aspect ratio')
  }
  const expected=sample[view]
  if (!expected)return
  const preview=[width,height,first.width,first.height,last.width,last.height].slice(0,expected.length)
  measurements.push({key,expected,preview,cells})
  preview.forEach((value,i)=>close(key+' #'+i,value,expected[i]))
  const n=cells.length
  if(n===3){
    close(key+' right column',cells[1].x,first.width+4)
    close(key+' right row',last.y,last.height+4)
  } else if(n===4){
    close(key+' second row',last.y,last.height+4)
  } else if(n>=5){
    const start=n%3
    for(let i=start;i<n;i++){
      const row=Math.floor((i-start)/3), col=(i-start)%3
      close(key+' col '+i,cells[i].x,col*(width+4)/3)
      close(key+' row '+i,cells[i].y,(start?first.height+4:0)+row*(last.height+4))
    }
  }
}
async function test(){
  const browser=await chromium.launch({executablePath:process.env.CHROMIUM || undefined})
  try{
    const page=await browser.newPage()
    page.on('pageerror',e=>failures.push(e.message))
    await page.route(/^https?:/,route=>{failures.push('unexpected network request');return route.abort()})
    for(const sample of cases){
      for(const mobile of [false,true]){
        const id=sample.name+(mobile?'-mobile':'')
        await page.setViewportSize({width:mobile?390:928,height:1050})
        await page.goto(pathToFileURL(dir+id+'.html').href)
        await page.evaluate(()=>document.fonts.ready)
        await page.locator('.gallery img').evaluateAll(nodes=>Promise.all(nodes.map(img=>img.decode())))
        await inspect(page,sample,mobile?'mobile':'full')
        await page.locator('.components').screenshot({path:dir+id+'.png'})
        if(mobile)continue
        if(sample.spoiler){
          await page.locator('.media:not(.spoiled) img').first().click()
          await page.keyboard.press('ArrowLeft')
          assert.ok(!(await page.locator('dialog img').getAttribute('alt')).startsWith(id+' '+sample.items[0]+' '))
          await page.keyboard.press('Escape')
          await page.locator('.gallery .veil').click()
          assert.equal(await page.locator('.spoiled,dialog[open]').count(),0)
          await inspect(page,sample,'revealed')
        }
        if(sample.name==='DCG24'){
          await page.locator('.gallery img').first().click()
          await page.keyboard.press('ArrowRight')
          assert.match(await page.locator('dialog img').getAttribute('alt'),/^DCG24 B /)
          await page.locator('dialog .back').click()
          assert.match(await page.locator('dialog img').getAttribute('alt'),/^DCG24 A /)
          await page.keyboard.press('Escape')
          await page.locator('dialog').waitFor({state:'detached'})
        }
        for(const [view,width] of [['narrow',608],['slim',438],['tiny',278]]){
          await page.setViewportSize({width,height:970})
          await inspect(page,sample,view)
        }
      }
    }
    // A manually selected attachment has no dimensions at initial layout.
    await page.setViewportSize({width:928,height:720})
    await page.goto(pathToFileURL('build/doc-pages/media.html').href)
    const chooser=page.waitForEvent('filechooser')
    await page.locator('.media button').click()
    await (await chooser).setFiles(dir+'attachments/A.png')
    await page.locator('.media img').evaluate(img=>img.decode())
    const banner=await page.locator('.gallery').boundingBox()
    assert.equal(banner.width,600)
    assert.equal(banner.height,200)
    await page.locator('.media img').press('Enter')
    assert.equal(await page.locator('dialog[open]').count(),1)
    assert.equal(await page.locator('dialog .next').count(),0)
    await page.locator('dialog .close').click()
    await page.locator('dialog').waitFor({state:'detached'})
    fs.writeFileSync('build/gallery/geometry.json',JSON.stringify(measurements,null,2))
    assert.deepEqual(failures,[])
    console.log(cases.length+' galleries, '+measurements.length+' reference layouts, max error '+
      Math.max(...measurements.flatMap(m=>m.preview.map((n,i)=>Math.abs(n-m.expected[i]))))+' CSS px')
  }finally{await browser.close()}
}
test().catch(error=>{console.error(error);process.exitCode=1})
