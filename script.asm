!include "stdlib/io.asm"
!include "stdlib/str.asm"
!include "stdlib/time.asm"

lbl :main
    ascii "Hi, " 0
    const nptr 4

    push nptr
    push 256
    jsr :gets

    push 0
    jsr :strlen

    asciz "!" $
    push 5000
    jsr :sleep
    push 0
    jsr :puts
exit